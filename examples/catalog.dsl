table articles:
- id (entier, clé primaire, auto)
- auteur_id (entier, requis, référence: users)
- titre (texte, requis)
- created (date, par défaut)
table users:
- id (entier, clé primaire, auto)
- name (texte, requis)
- email (texte, unique)
