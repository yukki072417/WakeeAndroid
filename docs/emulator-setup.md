# エミュレータ起動手順

## 前提条件

以下が `.zshrc` に設定済みであること（新しいターミナルを開けば自動で有効）:

```bash
export JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
```

## インストール済みコンポーネント

| コンポーネント | バージョン |
|---|---|
| JDK | OpenJDK 17 (brew) |
| Android SDK Platform | 36 |
| Build Tools | 36.0.0 |
| Platform Tools | 37.0.0 |
| System Image | android-36-ext18 / google_apis / arm64-v8a |
| AVD | Pixel_API_36 (Pixel 6ベース) |

## エミュレータの起動

```bash
emulator -avd Pixel_API_36
```

### オプション

```bash
# スナップショットを使わずにコールドブート
emulator -avd Pixel_API_36 -no-snapshot-load

# バックグラウンドで起動
emulator -avd Pixel_API_36 &
```

## 起動完了の確認

```bash
# デバイスが接続されているか確認
adb devices

# ブートが完了したか確認（"1" が返れば完了）
adb shell getprop sys.boot_completed
```

## アプリのビルド・インストール・起動

```bash
# ビルド & インストール
./gradlew installDebug

# アプリを起動
adb shell am start -n com.yasuisoftwere.wakeupdetact/.MainActivity

# アプリを強制停止
adb shell am force-stop com.yasuisoftwere.wakeupdetact
```

## デバッグ

```bash
# クラッシュログを確認
adb logcat -s "AndroidRuntime" --format=brief

# logcat をリアルタイムで監視
adb logcat | grep wakeupdetact

# logcat をクリア
adb logcat -c
```

## AVD の管理

```bash
# AVD 一覧
avdmanager list avd

# AVD を再作成する場合
avdmanager create avd \
  -n Pixel_API_36 \
  -k "system-images;android-36-ext18;google_apis;arm64-v8a" \
  -d pixel_6 \
  --force

# 利用可能なシステムイメージを確認
sdkmanager --list | grep system-images
```

## トラブルシューティング

### `JAVA_HOME` が設定されていない

```bash
# 確認
echo $JAVA_HOME
java -version

# 設定されていなければ .zshrc を再読み込み
source ~/.zshrc
```

### `sdkmanager: command not found`

PATH にコマンドラインツールが含まれていない。フルパスで実行:

```bash
$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager --version
```

### エミュレータが遅い

```bash
# GPU アクセラレーションを有効にして起動
emulator -avd Pixel_API_36 -gpu host
```
