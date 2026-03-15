# Appium Mobile Test Project

Автотесты Android-приложений на `Appium + Java 22 + Selenide + JUnit 5 + Maven`.

## Что проверяется

1. `VK Видео` (`com.vk.vkvideo`)
   - Тест-класс: `VkVideoTest`
   - Тест `testVideoPlayback`: видео в ленте должно воспроизводиться.
   - Тест `testVideoDoesNotPlayWithoutNetwork`: без сети видео не должно воспроизводиться.
   - Перед началом сценария логика экрана закрывает попапы/экраны авторизации (`Skip`/`Пропустить` и т.п.).

2. `Алхимия: Головоломка` (`com.ilyin.alchemy`)
   - Тест-класс: `AlchemyTest`
   - Тест `hintShouldIncreaseAfterAd`:
      1. Нажать `Играть`.
      2. Открыть подсказки.
      3. Получить подсказку за просмотр рекламы.
      4. Проверить, что количество подсказок равно `4`.

## Требования

- macOS / Linux / Windows
- Java `22`
- Maven
- Android Studio с эмулятором `Android 11 (API 30)`
- Node.js + Appium
- Appium UIAutomator2 driver

## Установка окружения

```bash
npm install -g appium@3.2.0
appium driver install uiautomator2
```

## Подготовка APK

APK файлы хранятся в папке `apk/` в корне проекта:

```
apk/
  alchemy.apk
  vkvideo.apk
```

### Как скачать APK

Скачать напрямую с Google Play нельзя — используйте APKPure:

- **Алхимия:** https://apkpure.com/alchemy-craft-merge-elements/com.ilyin.alchemy
- **VK Видео:** https://apkpure.com/ru/vk-video-beta/com.vk.vkvideo

На странице нажмите `Download APK`. Если скачался файл `.xapk` — это архив, разархивируйте его:

```bash
# macOS / Linux
unzip com.ilyin.alchemy.xapk -d alchemy_unpacked
unzip com.vk.vkvideo.xapk   -d vkvideo_unpacked
```

Внутри будет файл `.apk` — переименуйте и положите в папку `apk/` проекта:

```bash
cp alchemy_unpacked/com.ilyin.alchemy.apk apk/alchemy.apk
cp vkvideo_unpacked/com.vk.vkvideo.apk    apk/vkvideo.apk
```

## Подготовка эмулятора

1. Запустить эмулятор в Android Studio (`Device Manager`) или через терминал:

```bash
emulator -avd <your_avd_name>
```

2. Убедиться, что устройство видно:

```bash
adb devices
```

3. Установить APK на эмулятор из папки `apk/` проекта:

```bash
adb install apk/alchemy.apk
adb install apk/vkvideo.apk
```

> **Важно:** устанавливать APK нужно каждый раз после пересоздания или очистки эмулятора.
> Если приложение уже установлено и вы хотите переустановить — добавьте флаг `-r`:
> ```bash
> adb install -r apk/alchemy.apk
> adb install -r apk/vkvideo.apk
> ```

## Запуск

1. Поднять Appium:

```bash
appium --port 4723 --allow-insecure uiautomator2:adb_shell
```

2. В другом терминале запустить тесты:

```bash
mvn test
```

## Конфигурация

Основные настройки в [src/test/java/config/DriverConfig.java](src/test/java/config/DriverConfig.java):

- `APPIUM_URL` (по умолчанию `http://127.0.0.1:4723`)
- `DEVICE_NAME` (по умолчанию `emulator-5554`)
- `noReset=false` — данные приложения сбрасываются перед каждым тестом
- `newCommandTimeout=120s`

Пример запуска с переменными окружения:

```bash
# macOS / Linux
APPIUM_URL=http://127.0.0.1:4723 DEVICE_NAME=emulator-5554 mvn test

# Windows
set APPIUM_URL=http://127.0.0.1:4723
set DEVICE_NAME=emulator-5554
mvn test
```

## Артефакты при падениях

При падениях Selenide сохраняет артефакты в `build/reports/tests`:

- `*.png` — скриншот экрана
- `*.xml` — page source (UIAutomator hierarchy)