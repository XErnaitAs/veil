# Veil

Boîte à outils de personnalisation pour Android (testée en visée Pixel 10a) : widgets, fonds d'écran, profils de réglages, le tout dans une interface sombre « liquid glass ».

## Fonctions de la v0.1

- **Interrupteur général** (écran d'accueil) et **tuile des réglages rapides** : un tap remet fond d'écran, luminosité et délai de veille comme avant.
- **Widgets** : Batterie, Horloge, Raccourcis (Wi-Fi, son, écran, Bluetooth).
- **Fonds d'écran** : 5 fonds générés + ta propre photo.
- **Profils** : Travail, Nuit, Économie (luminosité, veille, fond).

## Compiler l'APK avec GitHub

1. Crée un nouveau dépôt GitHub (privé si tu veux).
2. Envoie-y tout le contenu de ce dossier (le dossier `.github` compris).
3. Onglet **Actions** → « Build APK » → à la fin, télécharge l'artefact `veil-debug-apk`.
4. Décompresse, copie `app-debug.apk` sur le téléphone et installe-le (autorise l'installation depuis cette source).
5. Ajoute la tuile : réglages rapides → crayon → glisse « Veil ».

## Notes

- Pour la luminosité et la veille, l'app demande l'autorisation « Modifier les paramètres système ».
- Si ton fond d'écran d'origine est un fond animé, « désactiver » revient au fond par défaut du Pixel.
- Les widgets se rafraîchissent toutes les 30 min et à l'ouverture de l'app (économie de batterie).
