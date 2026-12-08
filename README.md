# MoneyTrack

Application Android de suivi des finances personnelles (montants en TND) : enregistrer ses revenus et dépenses, fixer des budgets par catégorie et visualiser où va son argent.

## Fonctionnalités
- **Tableau de bord** : solde, revenus et dépenses totaux, liste des transactions (ajout, modification, suppression).
- **Historique** : toutes les transactions avec filtre (Tout / Revenu / Dépense), recherche et suppression.
- **Statistiques** : totaux, solde net, répartition par catégorie avec graphique en anneau personnalisé, comparaison revenus / dépenses.
- **Budgets** : un budget par catégorie comparé aux dépenses réelles, avec progression globale et montant restant.

## Architecture
```
SplashActivity ──> MainActivity ──> TransactionsActivity
                        │──────────> StatisticsActivity ── DonutChartView
                        └──────────> BudgetActivity
          DatabaseHelper (SQLite : transactions, budgets)
```
| Classe | Rôle |
|---|---|
| `SplashActivity` | écran de démarrage (2 s) |
| `MainActivity` | tableau de bord et gestion des transactions |
| `TransactionsActivity` | historique, filtre et recherche |
| `StatisticsActivity` | statistiques et comparaison |
| `BudgetActivity` | budgets par catégorie |
| `DonutChartView` | vue personnalisée dessinée avec Canvas |
| `DatabaseHelper` | base SQLite `MoneyTrack.db` (version 2) |

Présentation du projet : [`docs/MoneyTrack_Presentation.pptx`](docs/MoneyTrack_Presentation.pptx).

## Technologies
Java, Android SDK (minSdk 27, targetSdk 36), SQLite, vues personnalisées, sans bibliothèque externe.

## Lancer
Ouvrir le dossier dans Android Studio, laisser Gradle se synchroniser, puis exécuter sur un émulateur ou un appareil.

## Auteurs
Chakib Chaieb et Haroun Ben Salem
