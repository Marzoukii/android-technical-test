# Choix techniques

Ce document explique les choix faits, leurs limites, les anomalies corrigées et la suite envisagée.

## Lancer le projet

Prérequis : JDK 17 à 23 (JDK 21 conseillé), SDK Android 36.

| Commande | Rôle |
|---|---|
| `./gradlew installDebug` | Installer l'application |
| `./gradlew testDebugUnitTest` | Tests unitaires |
| `./gradlew connectedDebugAndroidTest` | Tests de la base et des écrans, sur un appareil ou un émulateur |
| `./gradlew detekt lintDebug` | Analyse statique |

## Architecture

```mermaid
graph TD
    app --> albums[feature:albums]
    app --> details[feature:details]
    app --> data[core:data]
    albums --> domain[core:domain]
    details --> domain
    albums --> ui[core:ui]
    details --> ui
    data --> domain
    data --> network[core:network]
    data --> database[core:database]
```

- **`core:domain`** contient ce que les deux écrans partagent, en Kotlin pur : modèles, interface du repository et `ToggleFavoriteUseCase`.
- **Chaque feature** contient `ui` (`screens`, `states`, `intents`, `components`, `navigation`), `viewmodels` et `domain/usecases` pour ses propres actions.
- **Les `ViewModel`** passent par les use cases, jamais directement par le repository.
- **Les features** ne connaissent que le domaine et `core:ui` : utiliser Retrofit ou Room dans un écran ne compile pas.
- **`core:data`** relie le réseau et la base. Son repository est unique, car la liste et le détail lisent les mêmes albums.
- **`app`** assemble l'ensemble : injection et navigation.
- **`core:ui`** contient le bouton favori, commun aux deux écrans.

Parcours d'une donnée :

```
API → AlbumDto → AlbumEntity → Room → AlbumWithFavorite → Album → use case → UiState → écran
```

## Coroutines, Flow et Hilt

**Coroutines**

- Les `ViewModel` lancent le travail dans `viewModelScope` : il s'arrête avec l'écran.
- Le repository exécute l'appel réseau et les conversions sur `Dispatchers.IO`, injecté pour être remplaçable dans les tests.
- Seules les erreurs attendues sont interceptées (réseau, serveur, JSON) : l'annulation d'une coroutine n'est jamais bloquée.

**Flow**

- Room expose des `Flow` : toute écriture, favori ou synchronisation, met à jour l'écran sans rechargement.
- `combine` réunit les albums et l'état de la synchronisation dans un seul `UiState`.
- `stateIn` avec `WhileSubscribed(5 s)` garde l'état pendant une rotation et arrête l'écoute quand l'écran n'est plus visible.
- L'écran collecte avec `collectAsStateWithLifecycle`.

**Hilt**

- `@HiltViewModel` et l'injection par constructeur : les classes ne créent pas leurs dépendances.
- `@Binds` relie l'interface `AlbumRepository` du domaine à son implémentation, qui reste `internal` à `core:data`.
- La base et le service réseau sont des `@Singleton`.

## Choix et alternatives

| Sujet | Choix | Pourquoi | Alternative écartée | Limite acceptée |
|---|---|---|---|---|
| Présentation | MVI léger : un `UiState`, des `Intent`, un seul `onIntent` | État unique et actions explicites, proches du modèle de Compose | MVVM à plusieurs fonctions (un peu moins de code) ; bibliothèque MVI (trop lourde pour deux écrans) | Un fichier `Intent` par écran |
| Hors ligne | Room, seule source lue par l'interface | Même parcours avec ou sans réseau | Cache HTTP : pas de requêtes ni de favoris | Une synchronisation remplace toute la table, sauf si la réponse est vide |
| Favoris | Table séparée, jointe à la lecture | Une synchronisation ne peut pas les effacer | Colonne dans `albums` : à recopier à chaque synchronisation | L'id d'un album supprimé reste en base |
| Modules | Huit modules | Dépendances vérifiées à la compilation | Un seul module avec des packages | Beaucoup pour deux écrans ; choisi car l'énoncé évalue ce point |
| Domaine | Un use case par action | Les `ViewModel` ne dépendent que d'actions nommées ; une règle métier aura sa place sans modifier les écrans | Appeler le repository depuis le `ViewModel` : moins de fichiers | Pour l'instant, ils relaient l'appel au repository |
| Injection | Hilt | Graphe vérifié à la compilation, intégré aux `ViewModel` | Koin, injection manuelle | Génération de code |
| Navigation | Navigation Compose typée, seul l'id est transmis | Le détail relit la base : il fonctionne hors ligne et après la mort du processus | Passer l'album entier | Une lecture de plus en base |
| Réseau et images | Retrofit, kotlinx.serialization, Coil, Spark | Déjà présents et adaptés | – | – |
| Qualité | Detekt, Android Lint et GitHub Actions | Compilation, tests unitaires et analyse à chaque push sur `main` et `develop`, et à chaque pull request | – | Quelques règles adaptées à Compose |

## Anomalies corrigées

| Anomalie | Conséquence | Correction |
|---|---|---|
| `compileSdk` 35 | L'application ne compilait pas | `compileSdk` 36 |
| URL différente de celle de l'énoncé | Mauvaise source de données | URL de l'énoncé |
| `AlbumsViewModelTest` | Le test ne compilait pas | Test réécrit |
| `SharedFlow` sans replay et chargement lancé par l'écran | Liste perdue et rechargée à la rotation | `StateFlow`, chargement lancé par le `ViewModel` |
| `GlobalScope` | Travail non annulé avec l'écran | `viewModelScope` |
| Exceptions ignorées | Écran vide sans explication | États d'erreur et nouvelle tentative |
| `AnalyticsHelper` gardait une `Activity` | Fuite mémoire | Contexte d'application |
| Condition inversée sur les logs HTTP | Réponses journalisées en release | Logs en debug uniquement, sans le corps |
| `DetailsActivity` exportée et présente dans le lanceur | Deuxième icône, écran ouvert aux autres applications | Écran intégré à la navigation |
| Id non transmis au détail | Impossible d'afficher l'album choisi | Destination typée |
| `ChipTinted` cliquable par défaut | Toucher une étiquette n'ouvrait pas l'album | `TagTinted` |
| `modifier` de la carte réutilisé sur l'image | Mise en page fragile | Un modifier par élément |
| Barre d'état claire sur fond clair en mode sombre | Icônes illisibles | Thème sombre pris en charge |
| Certificat racine de l'API (ISRG Root X1) absent d'Android 7.0 (API 24) | Connexion HTTPS refusée : aucun album sur la version minimale demandée | Certificat embarqué dans `network_security_config.xml`, pour ce seul domaine |
| R8 désactivé | APK plus lourd | R8 et réduction des ressources |
| Règles de sauvegarde laissées en modèle | Comportement non décidé | Favoris sauvegardés, analytics exclus |

## Changements de configuration

Le `ViewModel` conserve l'état : une rotation ne relance pas d'appel réseau et garde la position dans la liste.
Après la mort du processus, l'id est restauré par la navigation et l'album relu en base.

## Performances

- Clés stables et `contentType` dans la liste ; les dimensions des vignettes sont fixes.
- Conversions et écritures hors du thread principal, en une transaction.
- Les 5 000 albums sont chargés en mémoire : acceptable à cette taille, voir la feuille de route.

## Tests

- **Unitaires** : lecture du JSON, valide ou mal formé, repository (succès, pannes, favoris), `ViewModel` des deux écrans.
- **Instrumentés** : requêtes Room sur le vrai SQLite, écrans Compose (erreur, clic, favori).

Des fakes remplacent les mocks : les tests vérifient un résultat, pas des appels internes.

## Feuille de route

| Priorité | Évolution | Intérêt | Effort |
|---|---|---|---|
| 1 | Tests sur émulateur dans l'intégration continue | Contrôler aussi la base et les écrans à chaque pull request | Moyen |
| 1 | Mise à jour d'AGP, Kotlin et des bibliothèques, par petites étapes | Sécurité et support | Moyen |
| 2 | Écran ou filtre des favoris | Retrouver ses favoris | Faible |
| 2 | Test de bout en bout du parcours liste → détail | Couvrir la navigation | Faible |
| 2 | Baseline Profile et mesure du défilement | Démarrage plus rapide, chiffres fiables | Moyen |
| 3 | Paging 3 avec Room | Nécessaire si le catalogue grandit nettement | Moyen |
| 3 | Synchronisation périodique avec WorkManager | Données fraîches à l'ouverture | Moyen |
