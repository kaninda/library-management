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
