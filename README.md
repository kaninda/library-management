[![Board Status](https://dev.azure.com/Kanindaarnaud/12ad4154-71ae-4d17-a501-5a3ec34b33c2/81dfd0ba-51fa-484c-ba12-532327c46d96/_apis/work/boardbadge/92e54a38-0dc5-4470-8d28-a0cac82c3ced)](https://dev.azure.com/Kanindaarnaud/12ad4154-71ae-4d17-a501-5a3ec34b33c2/_boards/board/t/81dfd0ba-51fa-484c-ba12-532327c46d96/Stories/)

# library-management

Démo d'**architecture hexagonale** (ports & adapters) en Java / Spring Boot, réalisée pour la chaîne YouTube **@CodewithKani**.

Le métier : une petite bibliothèque où l'on ajoute, emprunte, rend et retire des livres.

## L'idée en un schéma

```
              ┌──────────────── infrastructure ────────────────┐
              │                                                │
  HTTP ──▶ LivreController ──▶ ┌──────── domain ─────────┐     │
              │   (adapter in) │  ports in (5 use cases) │     │
              │                │           │             │     │
              │                │  LivreApplicationService│     │
              │                │           │             │     │
              │                │  Livre · Isbn · Statut  │     │
              │                │           │             │     │
              │                │  port out (Repository)  │     │
              │                └───────────┬─────────────┘     │
              │                            ▼                   │
              │                JpaLivreRepositoryAdapter ──▶ H2│
              │                       (adapter out)            │
              └────────────────────────────────────────────────┘
```

- Le **domaine** contient les règles métier. Il ne dépend de rien : ni Spring, ni JPA.
- L'**infrastructure** branche le domaine sur le monde extérieur : REST en entrée, base de données en sortie.
- Le domaine définit des **ports** (interfaces). L'infrastructure fournit les **adapters** qui les implémentent.

## Structure

```
library-management/
├── pom.xml                       pom parent : Java 25, versions, JUnit, AssertJ
├── domain/                       zéro dépendance (verrouillé par maven-enforcer)
│   └── com.aka.library
│       ├── domain.model          Livre, Isbn, StatutLivre
│       ├── domain.exception      exceptions métier
│       ├── domain.port.in        AjouterLivre, ConsulterLivre, EmprunterLivre, RendreLivre, RetirerLivre
│       ├── domain.port.out       LivreRepositoryPort
│       └── application.service   LivreApplicationService
└── infrastructure/               Spring Boot 4.2
    └── com.aka.library
        ├── LibraryManagementApplication
        └── infrastructure
            ├── configuration     ApplicationConfiguration (câblage du domaine)
            ├── adapter.in.web    LivreController, DTOs, GlobalExceptionHandler
            ├── adapter.out       JpaLivreRepositoryAdapter
            └── persistence       LivreJpaEntity, SpringDataLivreRepository
```

## Règles métier

| Statut | Emprunter | Rendre | Retirer |
|---|---|---|---|
| DISPONIBLE | ✅ | ❌ | ✅ |
| EMPRUNTE | ❌ | ✅ | ❌ |
| RETIRE | ❌ | ❌ | ❌ (état final) |

- On n'emprunte pas un livre déjà emprunté ; on ne rend pas un livre non emprunté.
- On ne retire qu'un livre disponible, et un livre retiré l'est définitivement.
- Le nom de l'emprunteur est obligatoire.
- L'ISBN est un ISBN-13 valide : 13 chiffres, tirets acceptés, clé de contrôle vérifiée.

## Prérequis

- Java 25
- Maven 3.9+

## Lancer le projet

```bash
mvn clean package
java -jar infrastructure/target/infrastructure-0.0.1-SNAPSHOT.jar
```

L'API écoute sur `http://localhost:8080`. La base H2 est en mémoire et repart à vide à chaque démarrage.

## API

| Verbe | URL | Action | Réponse |
|---|---|---|---|
| POST | `/api/livres` | ajouter un livre | 201 + livre |
| GET | `/api/livres/{isbn}` | consulter un livre | 200 + livre |
| POST | `/api/livres/{isbn}/emprunt` | emprunter | 204 |
| POST | `/api/livres/{isbn}/retour` | rendre | 204 |
| POST | `/api/livres/{isbn}/retrait` | retirer | 204 |

Les erreurs renvoient un JSON uniforme `{statut, erreur, message, horodatage}` :

| Cas | Code |
|---|---|
| Livre introuvable | 404 |
| Livre déjà existant, transition interdite | 409 |
| ISBN invalide, champ obligatoire manquant | 400 |

## Démo : cycle complet

```bash
# 1. Ajouter un livre (l'ISBN est normalisé : les tirets disparaissent)
curl -i -X POST localhost:8080/api/livres \
  -H "Content-Type: application/json" \
  -d '{"isbn":"978-2-07-036822-8","titre":"Le Petit Prince"}'

# 2. L'emprunter
curl -i -X POST localhost:8080/api/livres/9782070368228/emprunt \
  -H "Content-Type: application/json" \
  -d '{"emprunteur":"Arnaud"}'

# 3. Le consulter : statut EMPRUNTE, emprunteur et date du jour
curl -i localhost:8080/api/livres/9782070368228

# 4. Le rendre
curl -i -X POST localhost:8080/api/livres/9782070368228/retour

# 5. Le retirer
curl -i -X POST localhost:8080/api/livres/9782070368228/retrait
```

## Démo : cas d'erreur

```bash
# 409 : emprunter un livre retiré (à lancer après le cycle complet)
curl -i -X POST localhost:8080/api/livres/9782070368228/emprunt \
  -H "Content-Type: application/json" \
  -d '{"emprunteur":"Linda"}'

# 404 : ISBN valide mais inconnu
curl -i localhost:8080/api/livres/9780306406157

# 400 : ISBN avec une clé de contrôle fausse
curl -i localhost:8080/api/livres/9782070368229
```

## Tests

```bash
mvn test
```

12 tests unitaires sur le domaine, sans Spring ni Mockito :
- `IsbnTest` : normalisation, format, clé de contrôle ;
- `LivreTest` : emprunt, retour, retrait et transitions interdites ;
- `LivreApplicationServiceTest` : le service, avec un `InMemoryLivreRepository` (une `HashMap`) et une horloge figée (`Clock.fixed`).

## Étapes de la vidéo

Chaque étape est taguée : `git checkout etape-N` ramène le projet à cet état.

| Tag | Contenu |
|---|---|
| `etape-1` | Le domaine : modèle, ports, service |
| `etape-2` | L'infrastructure : REST, JPA, H2, configuration |
| `etape-3` | Les tests unitaires du domaine |
| `etape-4` | La gestion des erreurs HTTP |
| `etape-5` | Ce README |

## Chaîne de livraison sécurisée

### M1 — Traçabilité Azure Boards ↔ GitHub
- App GitHub « Azure Boards » installée sur ce seul repo (moindre privilège).
- Backlog : Epic #28 > Feature M1 #29 > Stories #37, #38.
- Chaque commit/PR référence un work item avec `AB#<id>`.
- `Fixes AB#<id>` dans une PR fusionnée ferme la story automatiquement.
- Stories #37 et #38 fermées automatiquement par une PR « Fixes AB# ». 

### M2 — Protection de `main` (Pull request)
- Ruleset GitHub `protect-main` sur la branche par défaut : PR obligatoire, pas de push direct, pas de force push ni de suppression, aucun bypass (admins compris).
- Status check obligatoire `ab-link` (GitHub Actions, `.github/workflows/check-ab.yml`) : la PR doit référencer un work item `AB#<id>` dans le titre ou la description.
- Relecture : 0 approbation (lab mono-développeur, GitHub interdit l'auto-approbation). En contexte régulé : ≥ 1 approbation + `CODEOWNERS` sur `.github/` (principe des quatre yeux).
- Story #39 (Feature M2 #30) fermée par la PR #3 « Fixes AB#39 ».


### M3 — Build et scans (Azure Pipelines)
- Pipeline `azure-pipelines.yml` lancé sur chaque PR vers `main` et après chaque merge, découpé en templates (`templates/`).
- Secrets : Gitleaks sur tout l'historique Git.
- Build Maven (JDK 25), 12 tests, couverture du domaine de 80 % (build rouge sous 75 %).
- SBOM CycloneDX archivé à chaque run, puis scanné par Trivy : rouge si une faille HIGH ou CRITICAL a un correctif.
- Gitleaks et Trivy : versions figées et empreintes SHA-256 vérifiées.
- Check `kaninda.library-management` obligatoire dans le ruleset `protect-main`.
- Story #40 (Feature M3 #31) fermée par la PR #5 « Fixes AB#40 ».

### M4 — Artefacts versionnés (ACR et Azure Artifacts)
- Une seule version par run (`0.1.N`), portée par le run, l'image et le jar.
- Infra en Terraform : `infra/bootstrap` (state distant, identité du pipeline, feed ; durable) et `infra` (groupe de ressources, ACR ; détruit en fin de session).
- Connexion Azure DevOps → Azure par identité fédérée : aucun mot de passe stocké, un seul droit (`AcrPush` sur l'ACR).
- Image : jar déjà testé, base Alpine à jour, utilisateur non root, scannée par Trivy avant publication.
- Jar `domain` publié dans le feed Azure Artifacts `library-maven`.
- Publication uniquement depuis `main` ; sur une PR, tout est construit et contrôlé, rien n'est publié.
- Étapes manuelles : `az login`, puis `terraform apply` dans `infra/bootstrap` (une fois) et dans `infra` (à chaque session).
- Story #41 (Feature M4 #32) fermée par la PR #6 « Fixes AB#41 ».
## M5 — Staging (Container Apps + Key Vault)

**But** : déployer automatiquement chaque version fusionnée sur `main` dans un
environnement de répétition, par digest, sans mot de passe dans le code.

**Ce qui est créé (Terraform, `infra/staging.tf`)**
- `id-library-app` : identité managée de l'application (`AcrPull` sur l'ACR, lecture seule sur Key Vault)
- `kv-library-<suffixe>` : Key Vault, secret `datasource-password` (généré par Terraform)
- `cae-library` : environnement Container Apps
- `ca-library-staging` : Container App (1 réplica, H2 en mémoire, port 8080)
- Rôle `Contributor` sur la Container App pour l'identité du pipeline

**Pipeline** : stage `DeployStaging` (environment `staging`, uniquement sur `main`) :
tag `0.1.N` → digest dans l'ACR → `az containerapp update --image …@sha256:…`.

**Prérequis manuels (une fois par abonnement)**
- `az provider register --namespace Microsoft.App`

**Création initiale** (une image doit déjà exister dans l'ACR)
```bash
cd infra
terraform apply -var "image=acrlibrary4me4db.azurecr.io/library-management@sha256:<digest>"
```
Ensuite, l'image est gérée par le pipeline (`ignore_changes` côté Terraform).

**Fin de session** : `terraform destroy -var "image=…"` dans `infra/` (jamais dans `infra/bootstrap`).

**Choix** : H2 plutôt que PostgreSQL (app inchangée, gratuit) ; Container Apps plutôt qu'AKS (PaaS, coût ≈ 0 en démo).

## M6 — Approbation et production

**But** : ne livrer en production que ce qui a été testé en staging et approuvé par une personne.

**Ce qui est créé (Terraform)**
- `infra/bootstrap/environments.tf` : environment `production`, autorisé pour ce seul pipeline, avec approbation (48 h max)
- `infra/production.tf` : Container App `ca-library-prod`, secret `datasource-password-prod`, rôle `Contributor` du pipeline sur cette app

**Pipeline** : `DeployStaging` → contrôle `/actuator/health` → approbation → `DeployProduction` avec le même digest → contrôle de santé.
Le même template `templates/deploiement.yml` sert aux deux déploiements.

**Avant un apply dans `infra/bootstrap`** : `export TF_VAR_approbateur='<e-mail Azure DevOps>'`

**Choix** : projet solo, donc `requester_can_approve = true` ; en entreprise, `false` (quatre yeux).

## M7 — Monitoring (App Insights + alerte)

**But** : voir ce qui se passe en staging et en production, et être prévenu quand des requêtes échouent en production.

**Ce qui est créé (Terraform, `infra/monitoring.tf`)**
- `log-library` et `appi-library` : stockage et App Insights, communs aux deux environnements (plafond 0,15 Go par jour)
- Secret `appinsights-connection-string` dans Key Vault, lu par l'identité de l'application
- `alerte-prod-requetes-en-echec` : plus de 5 requêtes en échec en 5 minutes sur `library-prod` → e-mail (`ag-library`)

**Image** : agent Java App Insights 3.7.11, empreinte SHA-256 vérifiée, code de l'application inchangé.

**Avant un apply** : `export TF_VAR_alerte_email='<e-mail>'`

**Étape manuelle** : confirmer l'adresse avec le code envoyé par Azure.

**Avant un destroy** : supprimer à la main le groupe d'action « Application Insights Smart Detection », créé par Azure hors Terraform.
