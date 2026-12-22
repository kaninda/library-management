# Surveillance (M7) : App Insights, commun à staging et prod.

# Là où les données sont stockées
resource "azurerm_log_analytics_workspace" "logs" {
  name                = "log-library"
  resource_group_name = azurerm_resource_group.app.name
  location            = azurerm_resource_group.app.location
  sku                 = "PerGB2018"
  retention_in_days   = 30
  daily_quota_gb      = 0.15 # plafond : reste sous 5 Go par mois
}

# La salle de contrôle
resource "azurerm_application_insights" "appi" {
  name                = "appi-library"
  resource_group_name = azurerm_resource_group.app.name
  location            = azurerm_resource_group.app.location
  workspace_id        = azurerm_log_analytics_workspace.logs.id
  application_type    = "web"
}

# Son adresse, rangée dans Key Vault
resource "azurerm_key_vault_secret" "appi" {
  name         = "appinsights-connection-string"
  value        = azurerm_application_insights.appi.connection_string
  key_vault_id = azurerm_key_vault.kv.id
}

variable "alerte_email" {
  description = "Adresse qui reçoit les alertes (via TF_VAR_alerte_email)"
  type        = string
}

# Qui prévenir
resource "azurerm_monitor_action_group" "equipe" {
  name                = "ag-library"
  resource_group_name = azurerm_resource_group.app.name
  short_name          = "library"

  email_receiver {
    name          = "responsable"
    email_address = var.alerte_email
  }
}

# Quand prévenir : plus de 5 requêtes en échec en 5 minutes, en prod
resource "azurerm_monitor_metric_alert" "prod_echecs" {
  name                = "alerte-prod-requetes-en-echec"
  resource_group_name = azurerm_resource_group.app.name
  scopes              = [azurerm_application_insights.appi.id]
  description         = "Plus de 5 requêtes en échec en 5 minutes sur library-prod"
  severity            = 2
  frequency           = "PT1M"
  window_size         = "PT5M"

  criteria {
    metric_namespace = "microsoft.insights/components"
    metric_name      = "requests/failed"
    aggregation      = "Count"
    operator         = "GreaterThan"
    threshold        = 5

    dimension {
      name     = "cloud/roleName"
      operator = "Include"
      values   = ["library-prod"]
    }
  }

  action {
    action_group_id = azurerm_monitor_action_group.equipe.id
  }
}
