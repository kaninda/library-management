# Dépôt de jars Maven dans Azure Artifacts.

resource "azuredevops_feed" "maven" {
  name       = "library-maven"
  project_id = data.azuredevops_project.library.id
}

# Retrouve le compte du pipeline (Build Service), nommé par l'id du projet
data "azuredevops_users" "build_service" {
  principal_name = data.azuredevops_project.library.id
  subject_types  = ["svc"]
}

# Groupe de ceux qui ont le droit de publier
resource "azuredevops_group" "publication" {
  scope        = data.azuredevops_project.library.id
  display_name = "Publication library"
  description  = "Peut publier dans le feed library-maven"
}

# Seul membre : le compte du pipeline, choisi par son nom
resource "azuredevops_group_membership" "pipeline" {
  group = azuredevops_group.publication.descriptor
  members = [
    one([
      for compte in data.azuredevops_users.build_service.users : compte.descriptor
      if startswith(compte.display_name, "library-management Build Service")
    ])
  ]
}

# Le groupe peut publier dans ce feed
resource "azuredevops_feed_permission" "publication" {
  feed_id             = azuredevops_feed.maven.id
  project_id          = data.azuredevops_project.library.id
  role                = "contributor"
  identity_descriptor = azuredevops_group.publication.descriptor
}
