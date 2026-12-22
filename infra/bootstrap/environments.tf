# ---------- Le pipeline (lecture seule) ----------

# Retrouve le pipeline existant par son nom, sans le créer ni le modifier.
# Son id sert à l'autoriser sur staging et sur production.
data "azuredevops_build_definition" "library" {
  project_id = data.azuredevops_project.library.id
  name       = "kaninda.library-management"
}

# ---------- Staging (M5) ----------

# L'environment : une « porte » dans Azure DevOps. Il garde l'historique
# des déploiements, mais ne crée rien dans Azure (l'app est dans infra/staging.tf).
# Pas d'approbation ici : le déploiement en staging est automatique.
resource "azuredevops_environment" "staging" {
  project_id  = data.azuredevops_project.library.id
  name        = "staging" # même nom que "environment: staging" dans azure-pipelines.yml
  description = "Répétition générale : Container Apps (M5)"
}

# La clé de la porte : n'autorise que CE pipeline à déployer dans staging
# (moindre privilège). Sans elle, le run attend une autorisation manuelle.
resource "azuredevops_pipeline_authorization" "staging" {
  project_id  = data.azuredevops_project.library.id
  resource_id = azuredevops_environment.staging.id           # quelle porte
  type        = "environment"                                # quel type de ressource protégée
  pipeline_id = data.azuredevops_build_definition.library.id # quel pipeline
}

# Mon identifiant Azure DevOps, fourni hors du code (le repo est public)
variable "approbateur" {
  description = "Adresse e-mail Azure DevOps de la personne qui approuve la prod"
  type        = string
}

resource "azuredevops_environment" "production" {
  project_id  = data.azuredevops_project.library.id
  name        = "production"
  description = "Mise en service après approbation (M6)"
}

# N'autorise que CE pipeline à déployer en production
resource "azuredevops_pipeline_authorization" "production" {
  project_id  = data.azuredevops_project.library.id
  resource_id = azuredevops_environment.production.id
  type        = "environment"
  pipeline_id = data.azuredevops_build_definition.library.id
}

# Retrouve le compte de l'approbateur
data "azuredevops_users" "approbateur" {
  principal_name = var.approbateur
}

# Le feu vert humain
resource "azuredevops_check_approval" "production" {
  project_id           = data.azuredevops_project.library.id
  target_resource_id   = azuredevops_environment.production.id
  target_resource_type = "environment"

  approvers    = [one(data.azuredevops_users.approbateur.users).id]
  instructions = "Vérifier : staging UP, scans verts, digest identique à staging."

  requester_can_approve = true # projet solo ; en entreprise : false (quatre yeux)
  timeout               = 2880 # minutes : sans réponse sous 48 h, le déploiement est refusé
}
