# Maxik — неофициальный клиент MAX для Android

Maxik — открытый клиент мессенджера MAX для Android, основанный на проекте
[**Авенариус / Avenarius**](https://github.com/eizemazal/avenarius) (GNU GPL v3.0).
Пакет приложения: `ru.solarsolaroff.maxik`.

> Maxik не связан с сервисом MAX и не использует его официальные APK, логотипы
> или товарные знаки. Сообщения, как и в других неофициальных клиентах, проходят
> через серверы MAX.

## Что добавлено по сравнению с Avenarius

- **Без телеметрии**: в основе Avenarius нет рекламных/аналитических SDK; в Maxik
  отключены резервное копирование и перенос данных Android (`allowBackup=false`,
  правила `backup_rules.xml` / `data_extraction_rules.xml`), а открытый HTTP
  разрешён только для loopback-адресов локального ИИ (`network_security_config.xml`).
- **ИИ-ассистент** (Настройки → Сообщения → «ИИ-ассистент»):
  - **Пересказ непрочитанных** — кнопка с иконкой робота в шапке чата при наличии
    непрочитанных сообщений; краткий пересказ появляется над полем ввода.
  - **Подсказки ответа** — введите в чате `/ai` или `/ai <задача>` (например,
    `/ai вежливо откажись`); ИИ предложит три варианта, нажатие вставляет текст
    в поле ввода. ИИ **никогда не отправляет сообщения сам**.
  - Провайдеры: любой OpenAI-совместимый эндпоинт (`/chat/completions`; по
    умолчанию локальный Ollama `http://127.0.0.1:11434/v1`, модель `qwen2.5:3b`)
    или Anthropic (`claude-sonnet-4-5`). Удалённый HTTP запрещён — только HTTPS.
  - **Личные данные**: по умолчанию телефоны, номера карт и e-mail заменяются
    метками (`[телефон]`, `[номер]`, `[email]`) перед отправкой в модель.
  - **Согласие на облако**: перед первым запросом на удалённый эндпоинт (Anthropic
    или нелокальный OpenAI-совместимый URL) показывается отдельное подтверждение.
  - **Ключи API** хранятся только на устройстве: AES-256-GCM через Android Keystore
    (`AndroidSecretVault`), шифртекст в отдельном `SharedPreferences`-файле
    `maxik_secrets`, который исключён из резервных копий и не логируется. Ключи
    никогда не отправляются серверам мессенджера. В интерфейсе хранимый ключ не
    показывается — только факт его наличия.

## Сборка

Требования: JDK 17, Android SDK с платформой `android-36` и build-tools `36.0.0`
(путь к SDK — в `local.properties` или `ANDROID_HOME`).

### Подписанный release APK одной командой

```bash
./scripts/build-release.sh
```

Скрипт берёт ключ подписи из `keystore.properties` в корне проекта (или из
переменных `MAXIK_KEYSTORE`, `MAXIK_KEYSTORE_PASSWORD`, `MAXIK_KEY_ALIAS`,
`MAXIK_KEY_PASSWORD`), собирает `:composeApp:assembleRelease`, проверяет подпись
через `apksigner`, кладёт результат в `dist/Maxik-1.0.0.apk` и копирует его в
`/storage/emulated/0/Download/Maxik-1.0.0.apk`, если папка доступна.
Версию можно переопределить: `MAXIK_VERSION_NAME=1.0.1 ./scripts/build-release.sh`.

`keystore.properties` и `keystore/` добавлены в `.gitignore` — не публикуйте их.

### Debug-сборка

```bash
./gradlew :composeApp:assembleDebug -Pandroid.aapt2FromMavenOverride=/root/tools/aapt2
```

(параметр `aapt2FromMavenOverride` нужен только на aarch64/телефоне; на обычном
компьютере можно без него).

### Тесты

```bash
./gradlew :composeApp:desktopTest -Pandroid.aapt2FromMavenOverride=/root/tools/aapt2
```


## Сборка через GitHub Actions

В репозитории есть workflow `.github/workflows/android.yml`. На каждый push/PR он
запускает тесты и собирает debug APK, а если добавлены секреты подписи — ещё и
подписанный release APK. При push тега вида `v1.0.0` подписанный APK
прикрепляется к GitHub Release.

Секреты репозитория (Settings → Secrets and variables → Actions):

- `KEYSTORE_BASE64` — `base64 -w0 keystore/maxik-release.jks`;
- `KEYSTORE_PASSWORD` — пароль хранилища из `keystore.properties`;
- `KEY_ALIAS` — `maxik` (из `keystore.properties`);
- `KEY_PASSWORD` — пароль ключа из `keystore.properties`.

Без секретов workflow всё равно соберёт debug APK и запустит тесты; готовые APK
лежат в Artifacts запуска. Не коммитьте `keystore.properties` и `keystore/`.

## Лицензия и исходный код

Maxik — производная работа от Avenarius и распространяется под **GNU GPL v3.0**
(см. `LICENSE`, `NOTICE`). Оригинальный проект:
<https://github.com/eizemazal/avenarius>. При распространении APK или исходников
обязательно сохраняйте `LICENSE`/`NOTICE` и предоставляйте доступ к исходному
коду этой изменённой версии на условиях GPL-3.0.
