# Interface Angular CSR

Cette application Angular autonome consomme les API REST de l'application Spring Boot. Elle est servie séparément et n'est pas intégrée aux ressources statiques Thymeleaf.

## Prérequis

- Node.js `24.15.0` (ou une version compatible Angular 22.3.1)
- npm `11.12.1`
- Backend Spring Boot démarré séparément sur `http://localhost:8080`

## Installation et lancement

Depuis PowerShell :

```powershell
Set-Location C:\Projets\internship-management\internship-management\frontend
npm ci
npm start
```

Ouvrir ensuite `http://localhost:4200`. Le proxy Angular transmet les requêtes `/api/**` vers `http://localhost:8080`; aucun réglage CORS n'est nécessaire.

Se connecter avec un compte existant. Les comptes provisionnés avec un mot de passe temporaire sont dirigés vers le formulaire obligatoire de changement de mot de passe. L'interface n'enregistre aucun mot de passe ni identifiant de session dans le stockage du navigateur.

## Vérification

```powershell
npm test
npm run build
```

Le build de production est écrit dans `dist/frontend/`.
