# Gestion Échange Étudiant

Application web JEE de gestion des échanges d'étudiants (projet ENSA Agadir).
Les universités partenaires proposent des offres de mobilité, les responsables les valident,
les étudiants postulent avec leurs documents, puis le responsable et l'université traitent les candidatures.

## Technologies
- Jakarta EE 10 : Servlets, JSP, filtres (Tomcat 10.1)
- Hibernate 6 (JPA) + MySQL
- BCrypt (jbcrypt) pour les mots de passe
- Maven, JDK 25

## Prérequis
- JDK 25
- MySQL 8+ démarré sur `localhost:3306`
- Apache Tomcat 10.1
- IntelliJ IDEA (ou tout IDE avec Maven)

## Installation
1. Cloner le dépôt :
   ```
   git clone https://github.com/Saidala25/Gestion_Echange_Etudiant.git
   ```
2. Base de données : elle est créée automatiquement (`gestion_echange_etudiant`) au premier démarrage,
   et les tables aussi (`hibernate.hbm2ddl.auto=update`).
3. Mot de passe MySQL : créer le fichier `src/main/resources/db.local.properties` (ignoré par Git) :
   ```
   hibernate.connection.username=root
   hibernate.connection.password=VOTRE_MOT_DE_PASSE
   ```
4. Si votre base existait déjà avant la dernière version, exécuter une fois :
   ```sql
   USE gestion_echange_etudiant;
   ALTER TABLE offre MODIFY COLUMN responsable_id BIGINT NULL;
   ```
5. Configurer Tomcat 10.1 dans l'IDE, déployer l'artefact `Gestion_Echange_Etudiant:war exploded`,
   puis ouvrir `http://localhost:8080/Gestion_Echange_Etudiant/`.

## Dossier des documents
Les pièces jointes des candidatures (PDF, PNG, JPG, DOC, DOCX) sont enregistrées dans :
`<dossier utilisateur>/gestion-echange-uploads`
(par exemple `C:\Users\vous\gestion-echange-uploads`). Il est créé automatiquement.

## Comptes
Seuls les **étudiants** peuvent créer leur compte (page « Inscription »).
Les comptes responsable, université et administrateur sont créés par l'administrateur.

Le premier compte administrateur se crée directement en base, avec un mot de passe **haché en BCrypt**
(ne jamais stocker un mot de passe en clair). Ensuite, l'administrateur crée les autres comptes
depuis son tableau de bord.

Exemples de comptes de test (à créer vous-même) :

| Rôle | Email | Mot de passe |
|---|---|---|
| Administrateur | admin@ensa.ma | à définir |
| Responsable | responsable@ensa.ma | à définir |
| Université partenaire | lyon@univ.fr | à définir |
| Étudiant | via la page d'inscription | à définir |

Règle de mot de passe : celle affichée sur la page d'inscription.

## Fonctionnement

### Rôles
| Rôle | Zone | Actions principales |
|---|---|---|
| Étudiant | `/etudiant/` | consulter les offres, postuler avec des documents, suivre ses candidatures |
| Université partenaire | `/universite/` | proposer des offres, décision finale sur les candidatures retenues |
| Responsable | `/responsable/` | valider ou rejeter les offres proposées, créer des offres, retenir ou refuser les candidatures |
| Administrateur | `/admin/` | créer, modifier, désactiver et supprimer des comptes |

Les zones sont protégées par `AuthFilter` : un visiteur non connecté est renvoyé vers `/login`,
un utilisateur d'un autre rôle vers l'accueil.

### Cycle de vie d'une offre
```
Proposée par une université : EN_VALIDATION -> OUVERTE (validée) ou REJETEE
Créée par un responsable     : OUVERTE directement
OUVERTE -> FERMEE
```
Seules les offres `OUVERTE` (et non expirées) sont visibles des étudiants.

### Cycle de vie d'une candidature
```
EN_ATTENTE --(responsable : Retenir)--> PRE_ACCEPTEE --(université : Accepter)--> ACCEPTEE
EN_ATTENTE --(responsable : Refuser)--> REFUSEE
PRE_ACCEPTEE --(université : Refuser)--> REFUSEE
```

## Architecture
Architecture en couches : **JSP → Contrôleur (servlet) → Service → DAO → base de données**.

```
src/main/java/com/example/
  model/    entités JPA (Utilisateur et ses 4 rôles, Offre, Candidature, Document)
  dao/      accès aux données (Hibernate)
  service/  règles métier
  web/      servlets et AuthFilter
  util/     constantes de statuts, sessions, aides d'affichage
src/main/webapp/
  WEB-INF/  pages JSP (jsp/, views/) et fragments (jspf/)
  css/      feuille de style
```

Choix de conception :
- les contrôleurs ne contiennent pas de règles métier, tout passe par les services ;
- redirection après chaque POST (motif PRG) avec messages flash en session ;
- le rôle d'un utilisateur est fourni par `getRole()` (polymorphisme) : ajouter un rôle ne demande pas de modifier les `if` existants ;
- les valeurs affichées venant de la base sont échappées (`HtmlUtil.escape`) contre le XSS.

## Travailler en équipe (Git)
- Ne pas travailler directement sur `main` : créer une branche (`git checkout -b feature/nom`).
- Fusionner par **Pull Request** vers `main`.
- Ne jamais commiter `db.local.properties` ni de mot de passe.
- Pour le style : modifier `css/style.css` et les classes HTML des JSP, **sans toucher aux blocs `<% ... %>`**.
