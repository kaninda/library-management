# Connexion Azure DevOps -> Azure, sans mot de passe.

# Utilise ma session "az login"
provider "azuredevops" {
  org_service_url = "https://dev.azure.com/Kanindaarnaud"
}

# Lit ce qui existe déjà, sans rien créer
data "azurerm_subscription" "actuel" {}

data "azuredevops_project" "library" {
  name = "library-management"
}

data "azuredevops_build_definition" "pipeline" {
  project_id = data.azuredevops_project.library.id
  name       = "kaninda.library-management"
}

# 1. Le badge : l'identité du pipeline (aucun droit pour l'instant)
resource "azurerm_user_assigned_identity" "pipeline" {
  name                = "id-library-pipeline"
  resource_group_name = azurerm_resource_group.tfstate.name
  location            = azurerm_resource_group.tfstate.location
}

# 2. Le lecteur de badge : la connexion de service Azure DevOps
resource "azuredevops_serviceendpoint_azurerm" "azure" {
  project_id                             = data.azuredevops_project.library.id
  service_endpoint_name                  = "sc-azure-library"
  service_endpoint_authentication_scheme = "WorkloadIdentityFederation"
  azurerm_spn_tenantid                   = data.azurerm_subscription.actuel.tenant_id
  azurerm_subscription_id                = data.azurerm_subscription.actuel.subscription_id
  azurerm_subscription_name              = data.azurerm_subscription.actuel.display_name

  credentials {
    serviceprincipalid = azurerm_user_assigned_identity.pipeline.client_id
  }
}

# 3. La confiance : Azure n'accepte que les badges de cette connexion
resource "azurerm_federated_identity_credential" "pipeline" {
  name                      = "azure-devops"
  user_assigned_identity_id = azurerm_user_assigned_identity.pipeline.id
  audience                  = ["api://AzureADTokenExchange"]
  issuer                    = azuredevops_serviceendpoint_azurerm.azure.workload_identity_federation_issuer
  subject                   = azuredevops_serviceendpoint_azurerm.azure.workload_identity_federation_subject
}

# 4. L'autorisation : seul ce pipeline peut utiliser la connexion
resource "azuredevops_pipeline_authorization" "pipeline" {
  project_id  = data.azuredevops_project.library.id
  resource_id = azuredevops_serviceendpoint_azurerm.azure.id
  type        = "endpoint"
  pipeline_id = data.azuredevops_build_definition.pipeline.id
}
