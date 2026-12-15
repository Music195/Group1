# GameSample の説明

GameSample.zip として配布したファイルについての説明．
JavaFX でウインドウ3つ「タイトル画面」「ゲーム画面」「ゲームオーバー画面」を持つ GameSample を実行して，その実装方法を確認する．また，音声ファイル(mp3等)を再生する方法にも触れる．

※素材の提供元:
- https://aniani.me/yuyuyu/
- https://maou.audio/
- https://www.photo-ac.com/main/search?q=%E7%8C%AB&srt=dlrank

## 実行環境と実行方法

本課題では **Windows版の Liberica Full JDK 25** を使用する．授業で動作を確認したバージョンは 25.0.5.1+5（Windows x64）．

1. エクスプローラーで GameSample.zip を右クリックし，「すべて展開」を選ぶ．
2. 展開したフォルダを開き，GameSample.java，StageDB.java，TitleController.java などが見えるところまで移動する．エクスプローラーのアドレスバーに `powershell` と入力し Enter．そのフォルダで PowerShell が開く．
3. PowerShell で次のコマンドを1行ずつ実行する．

```
javac *.java
java GameSample
```

1行目でフォルダ内のすべての Java ソース（コントローラー含む）をコンパイルし，2行目でゲームを起動する．タイトル画面で「START」を押し，ゲーム画面に切り替わることを確認する．

※起動時に PowerShell に javafx.graphics や javafx.media に関する WARNING が表示されることがある．JDK 25 では JavaFX が画面表示や音声再生に必要な機能を利用する際の警告なので，ゲーム画面が開いたらそのまま操作を続けてよい．

## 画面遷移

*(PDF には各画面のスクリーンショットあり)*

- **タイトル画面**: START ボタンでゲーム画面へ．
- **ゲーム画面**: ゲーム要素は無い．効果音ボタンで SE が流れる．「TITLEに戻る」でタイトル画面へ，「GAMEOVER」でゲームオーバー画面へ．
- **ゲームオーバー画面**: 「TITLEに戻る」でタイトル画面へ．

## ファイル構成

```
GameSample/
├── GameMainController.java
├── GameOverController.java
├── GameSample.java
├── StageDB.java
├── TitleController.java
├── fxml/
│   ├── gameMain.fxml
│   ├── gameOver.fxml
│   └── title.fxml
├── img/
│   ├── cat.png
│   ├── gameover.png
│   └── title.png
└── sound/
    ├── fire.mp3
    ├── gamemain.mp3
    ├── gameover.mp3
    ├── honwakapuppu.mp3
    ├── magical.mp3
    └── title.mp3
```

## 仕組み

- **fxml フォルダ**: 3つの画面それぞれに対応する fxml がある．画像ファイルパスは fxml があるフォルダからの相対位置で指定する（fxml フォルダのひとつ上 `..` の `img` フォルダ）．
- **StageDB**: 各画面を出したり消したり，音楽を止めたり再生したりするための特別クラス（クラス変数とクラスメソッドのみ）．
  - 各画面を保持する `Stage` 3つと，音楽再生用の `MediaPlayer` 5つを持つ（`static private Stage titleStage` など）．
  - Stage: 非表示は `.hide()`，表示は `.show()`．
  - 音声: 再生は `.play()`，停止は `.stop()`．
  - 他クラスからは `getTitleStage()` などの get メソッドで取得する．クラス変数が null なら新規作成し，null でなければ既存のオブジェクトを返す．作ったインスタンスはクラス変数に保存し「再利用」する．
- **Controller**: `GameMainController.java`，`GameOverController.java`，`TitleController.java` が画面に対するユーザの行動に応じた処理を行う．画面1つに Controller 1つが対応する．

例: タイトル画面で START を押したときのメソッド（TitleController.java）

```java
@FXML
void onStartAction(ActionEvent event) {
    try {
        System.out.println("move to game main window!");
        StageDB.getTitleStage().hide();
        StageDB.getTitleSound().stop();
        StageDB.getGameMainStage().show();
        StageDB.getGameMainSound().play();
    } catch (Exception ex) {
        System.out.println(ex.getMessage());
    }
}
```

タイトル画面を消し(`.hide()`)，タイトル用 BGM を止め(`.stop()`)，ゲーム画面を表示し(`.show()`)，ゲーム画面用 BGM を再生(`.play()`)している．
