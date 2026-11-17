
# ① Java 17とMavenのビルド環境
FROM maven:3.9-eclipse-temurin-17 AS build

# ② コンテナ内の作業ディレクトリ
WORKDIR /app

# ③ Mavenの設定ファイルをコピー
COPY pom.xml .

# ④ Javaのソースコードをコピー
COPY src ./src

# ⑤ Spring Bootをjarファイルにビルド
RUN mvn -B -DskipTests package

# ⑥ 実行用のJava環境
FROM eclipse-temurin:17-jre

WORKDIR /app

# ⑦ 作成したjarファイルをコピー
COPY --from=build /app/target/*.jar app.jar

# ⑧ Spring Bootの使用ポート
EXPOSE 8080

# ⑨ Spring Bootを起動
ENTRYPOINT ["java", "-jar", "app.jar"]
