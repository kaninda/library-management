data "azuredevops_build_definition" "library" {
  project_id = data.azuredevops_project.library.id
  name       = "kaninda.library-management"
}

resource "azuredevops_environment" "staging" {
  project_id  = data.azuredevops_project.library.id
  name        = "staging"
  description = "Répétition générale : Container Apps (M5)"
}

# N'autorise que CE pipeline à déployer dans staging (moindre privilège)
resource "azuredevops_pipeline_authorization" "staging" {
  project_id  = data.azuredevops_project.library.id
  resource_id = azuredevops_environment.staging.id
  type        = "environment"
  pipeline_id = data.azuredevops_build_definition.library.id
}
