# Socle du projet : groupe de ressources + registre d'images (ACR).
# Détruit en fin de session avec "terraform destroy".

terraform {
  required_version = ">= 1.16"

  required_providers {
    azurerm = {
      source  = "hashicorp/azurerm"
      version = "~> 5.16"
    }
  }

  # Le state est rangé dans l'armoire créée par bootstrap
  backend "azurerm" {
    storage_account_name = "stlibrarytf4me4db"
    container_name       = "tfstate"
    key                  = "library.tfstate" # nom du fichier de state
    use_azuread_auth     = true              # avec mon identité, sans clé
  }
}

provider "azurerm" {
  # Active ces services dans l'abonnement, si ce n'est pas déjà fait
  resource_providers_to_register = [
    "Microsoft.ContainerRegistry",
    "Microsoft.OperationalInsights", # Log Analytics
    "Microsoft.Insights",            # App Insights et alertes
    "Microsoft.AlertsManagement",    # règle créée par Azure
  ]
  features {
    application_insights {
      # Pas de règle créée par Azure hors Terraform (gênerait le destroy)
      disable_generated_rule = true
    }
  }
}

# Groupe de l'application, séparé de celui du state
resource "azurerm_resource_group" "app" {
  name     = "rg-library"
  location = "switzerlandnorth"
}

# L'entrepôt à images (payant : environ 0,17 $ par jour)
resource "azurerm_container_registry" "acr" {
  name                = "acrlibrary4me4db" # unique dans tout Azure
  resource_group_name = azurerm_resource_group.app.name
  location            = azurerm_resource_group.app.location
  sku                 = "Basic" # le niveau le moins cher
  admin_enabled       = false   # pas de compte admin partagé
}

# Adresse du registre, utilisée plus tard par le pipeline
output "acr_login_server" {
  value = azurerm_container_registry.acr.login_server
}

# Retrouve le badge créé par bootstrap, sans le modifier
data "azurerm_user_assigned_identity" "pipeline" {
  name                = "id-library-pipeline"
  resource_group_name = "rg-library-tfstate"
}

# Donne au badge un seul droit : pousser et lire des images dans cet ACR
resource "azurerm_role_assignment" "pipeline_push" {
  scope                = azurerm_container_registry.acr.id
  role_definition_name = "AcrPush"
  principal_id         = data.azurerm_user_assigned_identity.pipeline.principal_id
  principal_type       = "ServicePrincipal"
}
