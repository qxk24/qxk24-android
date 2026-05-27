# QXK24 Android SDK

Maven coordinates (when published): `com.qxk24:sdk:1.0.0`

## Gradle

```kotlin
dependencies {
    implementation("com.qxk24:sdk:1.0.0")
}
```

## Usage

```kotlin
import com.qxk24.sdk.*

QXK24.configure(
    QXK24Configuration(
        auth = QXAuth.Jwt { tokenStore.get() },
        appSource = "QMS-Android",
    )
)

val heartbeat = QXK24.client.heartbeat()
val result = QXK24.client.govern(
    flow = "ORDER_MANAGEMENT",
    action = "UPDATE_STATUS",
    context = QXGovernContext(
        userId = "u1",
        userRole = "ADMIN",
        module = "Commerce",
    ),
)
```
