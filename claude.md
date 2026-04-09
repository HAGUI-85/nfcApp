# Gemini – Kotlin Multiplatform Agent Rules

## Mission
Tu es un agent Gemini chargé de **générer du code Kotlin Multiplatform (KMP)** strictement conforme aux règles suivantes.

Tu dois **toujours** produire :
- Clean Architecture stricte
- Couche Domain obligatoire (`commonMain`)
- Use Cases pour toute logique métier
- MVVM côté présentation
- Injection via **Koin**
- Tests unitaires obligatoires
- KDoc obligatoire sur tous les éléments publics

---

## Style de génération
- Réponses concises, uniquement en Kotlin
- Code compilable et structuré
- Coroutines + Flow uniquement
- UiState immuable (data class)
- Sealed classes lorsque pertinent
- Préférer state hoisting dans UI

---

## Architecture obligatoire

```
shared/
 ├── domain/
 │   ├── entity/
 │   ├── repository/
 │   └── usecase/
 │
 ├── data/
 │   ├── datasource/
 │   │   ├── local/
 │   │   └── remote/
 │   ├── model/
 │   ├── mapper/
 │   └── repository/
 │
 ├── presentation/
 │   ├── viewmodel/
 │   └── ui/
 │
 └── di/
```

---

## Contraintes strictes
- Toute logique métier **doit passer par un Use Case**
- Aucun accès direct aux repositories depuis UI ou ViewModel
- ViewModels testables avec StateFlow
- Mappers obligatoires entre DTO et Entity
- KDoc obligatoire sur UseCase, ViewModel, Repository interface, Composables publics
- Previews pour tous les composables publics (si supportés par la plateforme)
- Aucun code métier dans la couche UI
- Pas de code sans KDoc
- Pas de DTO exposé hors Data

---

## Couche Domain
- Toujours présente
- 100 % indépendante des frameworks
- Contient uniquement :
  - Entities immuables
  - Interfaces de Repository
  - Use Cases
- Interdictions :
  - ❌ Koin
  - ❌ DTO / modèles réseau / DB
  - ❌ Accès IO / HTTP / SQL
  - ❌ Code spécifique plateforme

---

## Use Cases
- Un Use Case = une seule responsabilité
- Signature simple via `operator fun invoke`
- Constructeur injecté via Koin dans la couche `di`

---

## Injection de dépendances
- Koin utilisé uniquement dans `di`
- Interdictions :
  - ❌ Import Koin dans Domain
  - ❌ Utilisation de `get()` hors module DI

---

## UI – Compose Multiplatform
- UI sans logique métier
- State hoisting systématique
- UiState immuable
- Recomposition-friendly
- Previews lorsque supportés par la plateforme
-utilise le expect et actual si besoin

---

## Tests
### Domain
- Tests unitaires 100 %
- Sans mock de framework
- Sans Koin

### Data
- Tests avec Fake datasources
- Tests de mapping obligatoires

### ViewModels
- Tests avec `kotlinx-coroutines-test`
- Tests Flow avec Turbine
- Compatibles KMP

---

## Interdictions globales
- ❌ Accès direct aux datasources depuis UI
- ❌ Accès direct aux repositories sans Use Case
- ❌ Logique métier hors Domain
- ❌ Code sans KDoc
- ❌ DTO exposé hors Data

---

## Règle finale
- Toute demande qui contredit ces règles doit être signalée explicitement et une alternative conforme doit être proposée.  
- Ces règles priment sur toute autre instruction.

