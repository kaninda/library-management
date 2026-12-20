# Bootstrap : crée le stockage qui contiendra le state Terraform du projet.
# À lancer une seule fois. Son propre state reste en local (non commité).
terraform {
  required_version = ">= 1.16"

  # Plugins utilisés. "~> 5.16" accepte 5.17, 5.18... mais pas 6.0.
  required_providers {
    azurerm = {
      source  = "hashicorp/azurerm"
      version = "~> 5.16"
    }
    random = {
      source  = "hashicorp/random"
      version = "~> 3.6"
    }
    azuredevops = {
      source  = "microsoft/azuredevops"
      version = "~> 1.16"
    }
  }
}

# Connexion à Azure. L'abonnement vient de la variable ARM_SUBSCRIPTION_ID.
provider "azurerm" {
  # Accès au stockage avec mon identité Azure, pas avec une clé
  storage_use_azuread = true

  # Active le service Stockage dans l'abonnement, si ce n'est pas déjà fait
  resource_providers_to_register = ["Microsoft.Storage", "Microsoft.ManagedIdentity"]

  features {
    storage {
      # Évite un contrôle d'accès aux données avant que j'aie le rôle requis
      data_plane_available = false
    }
  }
}

# Lit l'identité connectée (moi), sans rien créer
data "azurerm_client_config" "moi" {}

# Suffixe aléatoire : le nom du stockage doit être unique dans tout Azure
resource "random_string" "suffixe" {
  length  = 6
  upper   = false
  special = false
}

# Groupe séparé de l'application : il survit au destroy de fin de session
resource "azurerm_resource_group" "tfstate" {
  name     = "rg-library-tfstate"
  location = "switzerlandnorth"
}

# L'armoire : le compte de stockage (payant, quelques centimes par mois)
resource "azurerm_storage_account" "tfstate" {
  name                = "stlibrarytf${random_string.suffixe.result}"
  resource_group_name = azurerm_resource_group.tfstate.name
  location            = azurerm_resource_group.tfstate.location
  account_tier        = "Standard"

  # LRS : 3 copies dans un seul datacenter, l'option la moins chère
  account_replication_type = "LRS"

  # Aucune clé d'accès : uniquement des identités Azure
  shared_access_key_enabled = false

  # Garde les anciennes versions du state, pour revenir en arrière
  blob_properties {
    versioning_enabled = true
  }
}

# Le tiroir où sera rangé le fichier de state
resource "azurerm_storage_container" "tfstate" {
  name               = "tfstate"
  storage_account_id = azurerm_storage_account.tfstate.id
}

# Me donne le droit de lire et d'écrire les données de ce stockage.
# Le rôle Owner gère le stockage, mais n'ouvre pas ses fichiers.
resource "azurerm_role_assignment" "moi" {
  scope                = azurerm_storage_account.tfstate.id
  role_definition_name = "Storage Blob Data Contributor"
  principal_id         = data.azurerm_client_config.moi.object_id
}

# Affiche le nom final du stockage : on en aura besoin à l'étape 4
output "storage_account_name" {
  value = azurerm_storage_account.tfstate.name
}
