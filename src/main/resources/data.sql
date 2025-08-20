INSERT INTO user(name, gender, age, email)
     VALUES ("キラメキ太郎", "男性", 27, 'taro.kirameki@mail.com');
INSERT INTO user(name, gender, age, email)
     VALUES ("キラメキ次郎", "男性", 22, 'jiro.kirameki@mail.com');
INSERT INTO user(name, gender, age, email)
     VALUES ("キラメキ花子", "女性", 25, 'hanako.kirameki@mail.com');

     /*接続情報の設定でapplication.propertiesに
      spring.sql.init.mode=always としたため、
      アプリケーション起動時にデータベースの初期化が行なわれます。
      初期化では、 src/main/resources にある
       schema.sql および data.sql ファイルの内容が
       実行されます。*/