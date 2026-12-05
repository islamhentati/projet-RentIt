# RentIt — Frontend

React 18 · Vite · TypeScript · Tailwind CSS · React Router · Axios · Lucide

## Lancer

```bash
cd frontend
npm install
npm run dev        # http://localhost:5173
```

Le backend Spring Boot doit tourner sur `http://localhost:8080` (le proxy Vite redirige `/api` et `/ws`).
Comptes de démo (voir `sql/rentit.sql`) : `sophie@rentit.fr`, `karim@rentit.fr`, `claire@rentit.fr`.

## Pages

| Route | Page |
|---|---|
| `/` | Accueil : recherche, catégories, objets disponibles |
| `/catalogue` | Recherche et filtres (mot-clé, ville, catégorie, prix, disponibilité), synchronisés avec l'URL |
| `/objets/:id` | Détail, avis, réservation avec aperçu prix/caution/disponibilité (services SOAP) |
| `/connexion`, `/inscription` | Authentification JWT |
| `/tableau-de-bord` | Mes locations, demandes reçues, mes objets |
| `/objets/nouveau`, `/objets/:id/modifier` | Publier / modifier un objet |
| `/profil` | Profil et avis reçus |

## Structure

```
src/
  api/          client Axios (JWT, 401) + services par ressource
  context/      AuthContext, ToastContext
  components/   Navbar, Footer, ItemCard, BookingPanel, ReviewList, ui…
  pages/        une page par route
  lib/          formats (€, dates), libellés de statuts, icônes de catégories
  types/        types TypeScript alignés sur les DTO du backend
```
