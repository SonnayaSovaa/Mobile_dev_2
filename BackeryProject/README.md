# Техническая документация BackeryProject (Refactored)

Проект использует архитектуру **Clean Architecture** с четким разделением на слои и специализированными компонентами.

---

## 1. Слой представления (UI & ViewModels)

Приложение разделено на несколько функциональных ViewModels для улучшения поддержки кода:

*   **`UserViewModel`**:
    *   Взаимодействует с `UserRepository`.
    *   Методы: `login`, `register`, `logout`, `updateAvatar`, `updateUserRating`.
*   **`ProductViewModel`**:
    *   Взаимодействует с `ProductRepository` и `CategoryRepository`.
    *   Реализует сложную фильтрацию (имя, цена, категория) и управление корзиной.
*   **`OrderViewModel`**:
    *   Взаимодействует с `OrderRepository`.
    *   Методы: `getOrders`, `checkout`.
*   **`CommentViewModel`**:
    *   Взаимодействует с `CommentRepository` и `ToxicityClassifier`.
    *   Методы: `postComment` (с AI-проверкой), `deleteComment`.
*   **`WeatherViewModel`**:
    *   Работа с сетевым API погоды через Retrofit.
*   **`NavigationViewModel`**:
    *   Управляет текущим состоянием экрана (Navigation state).

---

## 2. Слой данных (Repositories & Sources)

Вместо общего репозитория используются независимые имплементации:

*   **`UserRepositoryImpl`**: Работа с Firebase Auth, SharedPreferences и таблицей пользователей в Room.
*   **`ProductRepositoryImpl`**: Управление каталогом (Room + NetworkApi) и состоянием корзины в оперативной памяти.
*   **`OrderRepositoryImpl`**: Сохранение заказов в локальной БД SQLite.
*   **`CommentRepositoryImpl`**: Управление отзывами в БД.
*   **`CategoryRepositoryImpl`**: Получение списка категорий из сети.

---

## 3. Слой бизнес-логики (Domain)

*   **Use Cases**: Каждый сценарий (напр. `LoginUseCase`) работает с конкретным интерфейсом репозитория, что исключает лишние зависимости.
*   **Models**: Чистые структуры данных (`Product`, `User` и др.).

---

## Аргументация рефакторинга
1.  **SRP (Single Responsibility Principle)**: Каждая ViewModel отвечает только за свою область (пользователь, товары или погода). Это упрощает отладку.
2.  **Декаплинг (Decoupling)**: Удаление `BakeryRepository` позволило модулям быть более независимыми. Теперь `ProductViewModel` не знает ничего о логике авторизации.
3.  **Масштабируемость**: Добавление новых функций (например, системы лояльности) теперь потребует создания отдельной ViewModel, не затрагивая существующий код.
4.  **Улучшенная навигация**: Вынос состояния экрана в `NavigationViewModel` позволил сделать переключение между разделами более предсказуемым.
