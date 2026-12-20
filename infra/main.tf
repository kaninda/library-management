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
  # Active le service ACR dans l'abonnement, si ce n'est pas déjà fait
  resource_providers_to_register = ["Microsoft.ContainerRegistry"]
  features {}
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
