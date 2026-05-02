# 🔐 AppCadastrarUsuario - Configuração do Firebase

Passo a passo para conectar o app ao Firebase.

---

## 1. Criar projeto no Firebase

1. Acesse [Firebase Console](https://console.firebase.google.com/)
2. Clique em **Adicionar projeto**
3. Nome do projeto: `AppCadastrarUsuario`
4. Pode desabilitar o Google Analytics (opcional)
5. Clique em **Criar projeto**

---

## 2. Adicionar app Android ao Firebase

1. No projeto Firebase, clique no ícone **Android** (Adicionar app)
2. **Nome do pacote Android**: `br.edu.fatecpg.appcadastrousuario`
3. **Apelido do app**: `AppCadastrarUsuario`
4. **Certificado SHA-1 de assinatura de depuração** (obrigatório para Google Sign-In)

Para gerar o SHA-1, abra o terminal e execute:

```bash
# Windows (PowerShell ou CMD)
keytool -list -v -keystore "%USERPROFILE%\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
```

```bash
# macOS / Linux
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

Copie o valor SHA-1 (formato `AB:CD:EF:12:34:...`) e cole no Firebase.

5. Clique em **Registrar app**

---

## 3. Baixar o google-services.json

1. Faça o download do arquivo `google-services.json`
2. No Android Studio, mude a visualização para **Project** (canto superior esquerdo)
3. Cole o arquivo dentro da pasta `app/` (mesmo nível do `build.gradle.kts`)

---

## 4. Habilitar métodos de autenticação

No Firebase Console:

1. Menu lateral → **Build** → **Authentication**
2. Clique em **Get started** (primeira vez)
3. Aba **Sign-in method**
4. Habilite **Email/senha** → Salvar
5. Habilite **Google** → selecione um email de suporte → Salvar

---

## 5. Criar banco Firestore

1. Menu lateral → **Build** → **Firestore Database**
2. Clique em **Criar banco de dados**
3. Selecione **Iniciar no modo de teste**
4. Região: `southamerica-east1` (São Paulo)
5. Clique em **Ativar**

---

## 6. Configurar Web Client ID no app

1. Abra o arquivo `app/google-services.json`
2. Procure pelo bloco `oauth_client` que tem `"client_type": 3`
3. Copie o valor de `client_id` (termina com `.apps.googleusercontent.com`)
4. Cole em `app/src/main/res/values/strings.xml`:

```xml
<string name="default_web_client_id">SEU_CLIENT_ID_AQUI.apps.googleusercontent.com</string>
```

---

## 7. Sincronizar e executar

1. No Android Studio: **File → Sync Project with Gradle Files**
2. Conecte um dispositivo ou inicie o emulador
3. Clique em **Run ▶**

---

## ⚠️ Solução de problemas

| Erro | Solução |
|----|----|
| `DEVELOPER_ERROR` (código 10) no Google Sign-In | SHA-1 não cadastrado. Adicione no Firebase e baixe novamente o `google-services.json` |
| `PERMISSION_DENIED` no Firestore | Em Firestore → Regras, libere para usuários autenticados:<br>`allow read, write: if request.auth != null;` |
| Email de verificação não chega | Verifique a pasta de Spam |
| Gradle sync falha | **File → Invalidate Caches → Restart** |
