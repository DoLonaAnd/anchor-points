# Anchor Points

現在地を名前付きのアンカーポイントとして保存（既定キー: B）。アイコン付きの一覧、並べ替え・絞り込み、自分のみ／全員共通の登録、OPまたはクリエイティブでのテレポート（別ディメンション可）、同じディメンション内の追跡HUD、お気に入り（★）とピン留め（一覧の上に固定）、登録済みの地点を現在地に移す編集。ホストとプレイヤーの両方に入っているときだけ、そのプレイヤーが使えます。

| Minecraft | バージョン | ソース |
|---|---|---|
| 1.7.10 | 1.1.0 | `1.7.10/` |
| 1.10.2 | 1.1.0 | `1.10.2/` |
| 1.12.2 | 1.3.0 | `1.12.2/` |

- modid: `anchorpoints`
- 配布jarのファイル名は常に `anchorpoints.jar`（Prismで同じMODとして上書きされるよう固定）。バージョンは `mcmod.info` で管理しています。
- 完成したjarは [Releases](../../releases) にあります。タグは `<Minecraftバージョン>-v<MODバージョン>`（例: `1.12.2-v1.3.0`）。

## フォルダ構成

```
<Minecraftバージョン>/
  src/main/java/       … Javaソース
  src/main/resources/  … mcmod.info・テクスチャ・モデル・言語ファイルなど
```

## ビルドについて

現在は Minecraft / Forge から作ったコンパイル用の部品を使って手元でビルドしています。これらは配布できないため、このリポジトリには含めていません。
ソースは Forge の通常のフォルダ構成（`src/main/java`・`src/main/resources`）に合わせてあるので、ForgeGradle のプロジェクトに入れてビルドすることもできます。

全MODの一覧は [dl47s-mods](https://github.com/DoLonaAnd/dl47s-mods) を見てください。

## ライセンス

MIT License
