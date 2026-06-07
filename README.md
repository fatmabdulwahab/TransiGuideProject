🧩 Android Compose UI Design

This project showcases my Jetpack Compose UI design. The design focuses on clean layout, responsive elements, and modern Android UI components.

🛠️ Technologies Used

Kotlin

Jetpack Compose

Material 3

Retrofit

Android Studio

 <img width="388" height="774" alt="image" src="https://github.com/user-attachments/assets/dd18f56f-d345-4a5d-9565-05d095f2ac33" />

## API setup

The bus list is now loaded from an API instead of hard-coded sample data.

Set these Gradle properties with your real backend values:

```bash
./gradlew assembleDebug \
  -PBUS_API_BASE_URL=https://your-domain.com/api/ \
  -PBUS_SEARCH_ENDPOINT=buses
```

`BUS_API_BASE_URL` must end with `/`.

The app sends:

```http
GET {BUS_API_BASE_URL}{BUS_SEARCH_ENDPOINT}?from={from}&to={to}
```

The response can be either a JSON array or an object containing one of these array keys:
`buses`, `routes`, `data`, `results`, or `items`.

Each bus item can use camelCase or snake_case field names:

```json
{
  "busNumber": "Bus 12",
  "ticketPrice": 10,
  "vehicleType": "Bus",
  "lastStation": "Main Station"
}
```
