# Hoshi ☆

Hoshi es una aplicación Android desarrollada en Kotlin para explorar, buscar y guardar animes utilizando la API pública Kitsu.

## Funcionalidades

- Mostrar los animes más populares.
- Buscar animes por nombre en tiempo real.
- Ver portada, título y puntuación de cada anime.
- Ver el detalle completo de un anime.
- Mostrar sinopsis, géneros, cantidad de episodios, estado de emisión e imagen HD.
- Agregar y quitar animes de favoritos.
- Guardar favoritos localmente con SQLite.
- Consultar los favoritos y su detalle sin conexión.
- Mostrar mensajes cuando no hay resultados o cuando ocurre un error de red.

## API utilizada

La consigna proponía Jikan API, pero no funcionaba bien, así que la aplicación consume la API pública:

Kitsu API (`https://kitsu.io/api/edge/`)

Endpoints utilizados:

- `anime?sort=popularityRank` para obtener los animes más populares.
- `anime?filter[text]=...` para realizar búsquedas.
- `anime/{id}` para obtener el detalle completo.
- `include=categories` para obtener los géneros.

## Arquitectura

La aplicación está organizada siguiendo el patrón MVVM:

- `Activity` y `Fragment`: muestran la interfaz y observan los datos.
- `ViewModel`: maneja la lógica de presentación y expone los datos con LiveData y StateFlow.
- `Repository`: centraliza el acceso a la API y a SQLite.
- `Retrofit Service`: define las peticiones HTTP a Kitsu (con Gson).
- `DTO`: representan el JSON tal cual lo devuelve la API.
- `SQLiteOpenHelper`: administra la persistencia local de favoritos.
- `Model`: representa los datos utilizados por la aplicación.

## Pantallas principales

- `SplashActivity`: pantalla inicial con el logo de Hoshi.
- `MainActivity`: contenedor principal de fragments con la barra de navegación inferior.
- `AnimeListFragment`: catálogo y buscador con RecyclerView.
- `FavoritesFragment`: listado de favoritos guardados en SQLite.
- `DetailActivity`: detalle del anime desarrollado con Jetpack Compose.

## Video demostrativo

Link al video: https://drive.google.com/file/d/13Q3_ua7f6ton0YsmRpXF5j-6hyqGN2fW/view?usp=sharing
