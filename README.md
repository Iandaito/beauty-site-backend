# 木花（このはな）｜バックエンド

























[![CI](https://github.com/Iandaito/beauty-site-backend/actions/workflows/ci.yaml/badge.svg)](https://github.com/Iandaito/beauty-site-backend/actions/workflows/ci.yaml)

化粧品ECサイト「木花」の REST API です。商品、在庫、注文、Stripe 決済、注文確認メール、管理者認証を担当します。

https://github.com/user-attachments/assets/16dda187-1aa0-48c5-9471-1e437fe9607a

<img width="1523" height="620" alt="美容サイト購入後のメール送信" src="https://github.com/user-attachments/assets/10ded0b6-400c-4f41-9a7a-d3658dab3fb0" />


- フロントエンド：[beauty-site](https://github.com/Iandaito/beauty-site)

## 使用技術

Java 17 / Spring Boot 4.1.2（Web MVC・Security・Data JPA・Validation・Mail）/ PostgreSQL 18 / Stripe Java SDK / Maven

## API

| メソッド | パス | 内容 | 権限 |
|---|---|---|---|
| GET | `/api/products` | 商品一覧 | 公開 |
| GET | `/api/csrf` | CSRFトークンの取得 | 公開 |
| POST | `/api/payment/create` | 注文の作成・決済の開始 | 公開 |
| GET | `/api/orders/token/{token}` | 注文詳細 | トークンを知る人 |
| POST | `/api/stripe/webhook` | Stripe からの通知 | Stripe署名 |
| POST | `/api/admin/login` | ログイン | 公開 |
| POST | `/api/admin/logout` | ログアウト | ログイン中の管理者 |
| GET | `/api/admin/me` | ログイン状態の確認 | 管理者 |
| PUT | `/api/admin/products/{id}` | 商品の更新 | 管理者 |
| GET | `/api/admin/orders` | 注文一覧 | 管理者 |

## 注文の流れ

1. 入力値を検証し、データベースの価格で合計金額を計算する
2. 在庫を取り置き、注文を `PENDING` で保存する
3. Stripe の PaymentIntent を作り、`clientSecret` を返す
4. 支払い後の Webhook を受け、注文を `PAID` にして確認メールを送る

| 状態 | 意味 |
|---|---|
| `PENDING` | 支払い待ち |
| `PAID` | 支払い完了 |
| `EXPIRED` | 期限切れ（在庫を戻す） |
| `CANCELED` | Stripe側で取り消し（在庫を戻す） |
| `FAILED` | 決済の作成に失敗（在庫を戻す） |
| `OUT_OF_STOCK` | 支払い後に在庫を確保できなかった |
| `REFUNDED` | 在庫不足のため返金済み |

## 設計で工夫した点

### 同時購入による売り越しを防ぐ

在庫の確認と減算を別々に行うと、同時購入で売り越す可能性があります。そのため「在庫が足りるときだけ減らす」条件付きの UPDATE を1回で行い、更新件数が0件なら在庫不足として409を返します。複数商品では商品ID順に更新し、デッドロックを起こりにくくしています。

在庫2個の商品を2個ずつ4件同時に購入する確認では、1件が成功、3件が409となり、在庫は0になりました（手動で実施）。

### 支払われない注文の在庫を戻す

1分ごとの定期処理で、作成から10分を過ぎた `PENDING` の注文を調べます。Stripe側で支払い済み・処理中の場合は取り消しません。未払いなら PaymentIntent を取り消し、在庫を戻します。

### Webhook の再送に備える

注文の行をロックして状態を確認し、支払い確定による在庫の二重減算を防ぎます。確認メールは送信済みフラグ、返金は Stripe の冪等キーを使い、重複しにくくしています。

### セキュリティ

- 管理APIは `ADMIN` ロールが必要。パスワードは BCrypt で照合
- セッションを使った CSRF 対策（Webhook は代わりに Stripe の署名を検証）
- CORS は `http://localhost:5173` のみ許可
- Bean Validation による入力検証。同じ商品は1注文で合計10個まで
- 回数制限：決済の作成は10分に10回、ログインは30分に3回まで（IPアドレスごと）
- エラー応答にスタックトレースを含めない
- パスワードやAPIキーは環境変数から読み込む

## 起動方法

必要なもの：Java 17、PostgreSQL 18、Stripe CLI

1. データベースを `localhost:5433` で起動します。フロントエンドのリポジトリの Docker Compose を使えます。データベース名は `beautysite`、ユーザー名は `beautyuser` です。

2. 環境変数を設定します。

   | 変数 | 内容 |
   |---|---|
   | `DB_PASSWORD` | データベースのパスワード |
   | `DB_URL` | 省略可（初期値は `jdbc:postgresql://localhost:5433/beautysite`） |
   | `MAIL_USERNAME` | 送信元の Gmail アドレス |
   | `MAIL_APP_PASSWORD` | Gmail のアプリパスワード |
   | `ADMIN_USERNAME` | 管理者のユーザー名 |
   | `ADMIN_PASSWORD` | 管理者のパスワード |
   | `STRIPE_SECRET_KEY` | Stripe のテスト用シークレットキー |
   | `STRIPE_WEBHOOK_SECRET` | 手順3で表示される `whsec_` から始まる値 |

3. Stripe CLI で Webhook を転送します。購入を試す間は、起動したままにします。

   ```powershell
   stripe listen --events payment_intent.succeeded,payment_intent.canceled --forward-to localhost:8080/api/stripe/webhook
   ```

4. アプリを起動します。テーブルは起動時に作られます。

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

5. 初回だけ、商品を登録します。

   ```sql
   INSERT INTO products (id, name, price, stock) VALUES
     (1, '化粧水', 1500, 10),
     (2, '美容液', 3000, 10),
     (3, '乳液', 2000, 10);
   ```
   
## 制作について

- 制作期間：2026年9月〜2026年12月（約3か月、学習期間を含む）
- 制作人数：1名
- AIの利用：設計の相談、コードレビュー、動作確認、画面デザイン、READMEの作成に Claude を使用

## 今後の課題

- 在庫の同時更新などの自動テスト
- 回数制限をサーバー間で共有する（現在はメモリ上で管理し、再起動で消える）
- 支払い済みなのに Webhook が届かなかった注文の自動確定
- フロントエンドのURLを環境変数にする
- 脆弱性診断（OWASP ZAP）と依存ライブラリの検査（OWASP Dependency-Check）を行い、見つかった問題を修正してセキュリティを強化する
- 管理者ログインの強化（多要素認証など）
