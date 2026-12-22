# Production (M6) : même modèle que staging, avec son propre secret.

# Mot de passe distinct de celui de staging
resource "random_password" "ds_prod" {
  length  = 24
  special = false
}

resource "azurerm_key_vault_secret" "ds_prod" {
  name         = "datasource-password-prod"
  value        = random_password.ds_prod.result
  key_vault_id = azurerm_key_vault.kv.id
}

resource "azurerm_container_app" "prod" {
  name                         = "ca-library-prod"
  resource_group_name          = azurerm_resource_group.app.name
  container_app_environment_id = azurerm_container_app_environment.env.id
  revision_mode                = "Single"

  # Le badge de l'app : lire l'image (ACR) et le secret (Key Vault)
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
    key_vault_secret_id = azurerm_key_vault_secret.ds_prod.versionless_id
    identity            = azurerm_user_assigned_identity.app.id
  }

  secret {
    name                = "appinsights"
    key_vault_secret_id = azurerm_key_vault_secret.appi.versionless_id
    identity            = azurerm_user_assigned_identity.app.id
  }

  # Adresse publique en HTTPS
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
    max_replicas = 1 # H2 en mémoire : une seule instance
    container {
      name   = "library"
      image  = azurerm_container_app.staging.template[0].container[0].image # celle de staging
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
        value = "library-prod" # nom affiché dans App Insights
      }
    }
  }

  # Après la création, seul le pipeline change l'image (après approbation)
  lifecycle {
    ignore_changes = [template[0].container[0].image]
  }

  depends_on = [azurerm_role_assignment.app_acrpull]
}

# Le pipeline peut déployer sur cette app, et seulement elle
resource "azurerm_role_assignment" "pipeline_deploy_prod" {
  scope                = azurerm_container_app.prod.id
  role_definition_name = "Contributor"
  principal_id         = azurerm_role_assignment.pipeline_push.principal_id
}

output "prod_url" {
  value = "https://${azurerm_container_app.prod.ingress[0].fqdn}"
}
