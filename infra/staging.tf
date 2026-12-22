variable "image" {
  description = "Image à déployer, par digest (acr.../library-management@sha256:...)"
  type        = string
}

data "azurerm_client_config" "current" {}

resource "random_password" "ds" {
  length  = 24
  special = false
}

# Identité de l'application
resource "azurerm_user_assigned_identity" "app" {
  name                = "id-library-app"
  resource_group_name = azurerm_resource_group.app.name
  location            = azurerm_resource_group.app.location
}

resource "azurerm_role_assignment" "app_acrpull" {
  scope                = azurerm_container_registry.acr.id
  role_definition_name = "AcrPull"
  principal_id         = azurerm_user_assigned_identity.app.principal_id
}

# Key Vault minimal (access policies : pas de délai de propagation RBAC)
resource "azurerm_key_vault" "kv" {
  name                       = "kv-library-4me4db"
  resource_group_name        = azurerm_resource_group.app.name
  location                   = azurerm_resource_group.app.location
  tenant_id                  = data.azurerm_client_config.current.tenant_id
  sku_name                   = "standard"
  rbac_authorization_enabled = false

  access_policy { # toi (Terraform écrit le secret)
    tenant_id          = data.azurerm_client_config.current.tenant_id
    object_id          = data.azurerm_client_config.current.object_id
    secret_permissions = ["Get", "List", "Set", "Delete", "Purge", "Recover"]
  }
  access_policy { # l'app (lecture seule)
    tenant_id          = data.azurerm_client_config.current.tenant_id
    object_id          = azurerm_user_assigned_identity.app.principal_id
    secret_permissions = ["Get"]
  }
}

resource "azurerm_key_vault_secret" "ds" {
  name         = "datasource-password"
  value        = random_password.ds.result
  key_vault_id = azurerm_key_vault.kv.id
}

# Container Apps
resource "azurerm_container_app_environment" "env" {
  name                = "cae-library"
  resource_group_name = azurerm_resource_group.app.name
  location            = azurerm_resource_group.app.location
}

resource "azurerm_container_app" "staging" {
  name                         = "ca-library-staging"
  resource_group_name          = azurerm_resource_group.app.name
  container_app_environment_id = azurerm_container_app_environment.env.id
  revision_mode                = "Single"

  identity {
    type         = "UserAssigned"
    identity_ids = [azurerm_user_assigned_identity.app.id]
  }

  registry {
    server   = azurerm_container_registry.acr.login_server
    identity = azurerm_user_assigned_identity.app.id
  }

  secret {
    name                = "datasource-password"
    key_vault_secret_id = azurerm_key_vault_secret.ds.versionless_id
    identity            = azurerm_user_assigned_identity.app.id
  }

  secret {
    name                = "appinsights"
    key_vault_secret_id = azurerm_key_vault_secret.appi.versionless_id
    identity            = azurerm_user_assigned_identity.app.id
  }

  ingress {
    external_enabled = true
    target_port      = 8080
    traffic_weight {
      percentage      = 100
      latest_revision = true
    }
  }

  template {
    min_replicas = 1
    max_replicas = 1
    container {
      name   = "library"
      image  = var.image
      cpu    = 0.5
      memory = "1Gi"
      env {
        name        = "SPRING_DATASOURCE_PASSWORD"
        secret_name = "datasource-password"
      }
      env {
        name        = "APPLICATIONINSIGHTS_CONNECTION_STRING"
        secret_name = "appinsights"
      }
      env {
        name  = "APPLICATIONINSIGHTS_ROLE_NAME"
        value = "library-staging" # nom affiché dans App Insights
      }
    }
  }

  # après la création, c'est le pipeline qui change l'image
  lifecycle {
    ignore_changes = [template[0].container[0].image]
  }

  depends_on = [azurerm_role_assignment.app_acrpull]
}

# Droit de déploiement pour le pipeline (même identité que AcrPush)
resource "azurerm_role_assignment" "pipeline_deploy" {
  scope                = azurerm_container_app.staging.id
  role_definition_name = "Contributor"
  principal_id         = azurerm_role_assignment.pipeline_push.principal_id
}

output "staging_url" {
  value = "https://${azurerm_container_app.staging.ingress[0].fqdn}"
}
