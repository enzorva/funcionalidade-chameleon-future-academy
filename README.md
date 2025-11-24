# 👁️ POC Funcionalidade da Chameleon Future Academy

Aplicativo mobile que detecta e conta piscadas em tempo real usando visão computacional.

## 📋 Arquitetura
```
┌─────────────────┐
│  React Native   │
│   (Expo)        │
│   Frontend      │
└────────┬────────┘
         │ HTTP POST
         │ (Base64 Image)
         ↓
┌─────────────────┐
│  Spring Boot    │
│   Backend       │
│   (Java)        │
└────────┬────────┘
         │ ProcessBuilder
         ↓
┌─────────────────┐
│  Python Script  │
│   MediaPipe     │
│  Face Detection │
└─────────────────┘
```

## 🛠️ Tecnologias

### Frontend (Mobile)
- **React Native** com Expo
- **expo-camera** para captura de vídeo
- **TypeScript**

### Backend
- **Spring Boot 4.0** (Java 17+)
- **Python 3.11** com MediaPipe
- **OpenCV** para processamento de imagem

## 📦 Estrutura do Projeto
```
meu-app-piscadas/
├── backend/                 # API Spring Boot
│   ├── src/
│   │   └── main/
│   │       └── java/br/com/fiap/blink_test/
│   │           ├── python/
│   │           │   └── detect_blink.py
│   │           ├── dto/
│   │           ├── BlinkController.java
│   │           └── BlinkDetectionService.java
│   ├── venv/               # Ambiente virtual Python
│   ├── pom.xml
│   └── mvnw
│
├── mobile/                 # App React Native
│   ├── components/
│   │   └── BlinkCounter.tsx
│   ├── app/
│   ├── package.json
│   └── app.json
│
└── README.md
```

## 🚀 Como Rodar

### Pré-requisitos

- **Java 17+** (JDK)
- **Python 3.11**
- **Node.js 18+** e npm
- **Expo CLI**: `npm install -g expo-cli`
- **Maven** (ou use o mvnw incluído)

---

### 1️⃣ **Backend (Spring Boot + Python)**

#### Configurar Python
```bash
cd backend

# Criar ambiente virtual
python -m venv venv

# Ativar ambiente virtual
# Windows:
venv\Scripts\activate
# Linux/Mac:
source venv/bin/activate

# Instalar dependências Python
pip install opencv-python mediapipe
```

#### Rodar o Backend
```bash
# Windows:
.\mvnw spring-boot:run

# Linux/Mac:
./mvnw spring-boot:run
```

O servidor estará rodando em: `http://localhost:8080`

**Endpoints disponíveis:**
- `GET /api/blink/health` - Health check
- `POST /api/blink/detect` - Detecta piscada em imagem Base64

---

### 2️⃣ **Frontend (React Native)**

#### Instalar Dependências
```bash
cd mobile
npm install
```

#### Configurar IP do Backend

Edite o arquivo `components/BlinkCounter.tsx`:
```typescript
// Linha 6: Coloque o IP da sua máquina
const BACKEND_URL = "http://SEU_IP_AQUI:8080/api/blink";
```

**Para descobrir seu IP:**
```bash
# Windows:
ipconfig

# Linux/Mac:
ifconfig
```

Procure pelo IP que começa com `192.168.x.x` ou `10.0.x.x`

#### Liberar Firewall (Windows)
```powershell
# Execute como Administrador:
New-NetFirewallRule -DisplayName "Spring Boot 8080" -Direction Inbound -LocalPort 8080 -Protocol TCP -Action Allow
```

#### Rodar o App
```bash
npx expo start
```

**Opções:**
- Pressione `a` para Android
- Pressione `i` para iOS  
- Escaneie o QR code com o app **Expo Go** no celular

⚠️ **Importante:** Celular e computador devem estar na **mesma rede WiFi**!

---

## 🎯 Como Usar

1. ✅ Inicie o backend (`mvnw spring-boot:run`)
2. ✅ Configure o IP correto no app
3. ✅ Abra o app no celular via Expo Go
4. ✅ Permita acesso à câmera
5. 👁️ Pressione **"Iniciar"** e pisque!

O contador vai aumentar a cada piscada detectada.

---

## 🔧 Configurações

### Ajustar Sensibilidade

No arquivo `components/BlinkCounter.tsx`:
```typescript
const BLINK_THRESHOLD = 0.25; // Quanto MENOR, mais sensível
```

**Valores recomendados:**
- `0.15` - Muito sensível (detecta piscadas leves)
- `0.20` - Sensibilidade média
- `0.25` - Menos sensível (apenas piscadas completas)

### Frequência de Detecção
```typescript
intervalRef.current = setInterval(async () => {
  await captureAndProcess();
}, 500); // Intervalo em milissegundos
```

---

## 📊 Como Funciona

### Eye Aspect Ratio (EAR)

O sistema calcula o **EAR** (Eye Aspect Ratio) usando MediaPipe:
```
EAR = (||p2-p6|| + ||p3-p5||) / (2 * ||p1-p4||)
```

- **EAR alto** (~0.25-0.35): Olho aberto
- **EAR baixo** (<0.15-0.20): Olho fechado (piscada)

Quando o EAR cai abaixo do threshold e volta a subir, uma piscada é contabilizada.

---

## 🐛 Troubleshooting

### Backend não inicia
```bash
# Verifique se a porta 8080 está livre
netstat -ano | findstr :8080

# Ou mude a porta no application.properties:
server.port=8081
```

### App não conecta ao backend
1. ✅ Backend está rodando?
2. ✅ Firewall liberado?
3. ✅ IP correto no código?
4. ✅ Mesma rede WiFi?

### Python não funciona
```bash
# Reinstale as dependências
pip uninstall opencv-python mediapipe
pip install opencv-python mediapipe --break-system-packages
```

### Flash/pisca na tela
Aumente o intervalo de captura:
```typescript
}, 1000); // 1 segundo entre capturas
```

---

## 📝 Endpoints da API

### `GET /api/blink/health`
**Response:**
```json
{
  "status": "OK",
  "message": "Blink detection service is running"
}
```

### `POST /api/blink/detect`
**Request:**
```json
{
  "image": "base64_encoded_image_data",
  "threshold": 0.15
}
```

**Response:**
```json
{
  "ear": 0.2567,
  "faceDetected": true
}
```

---

## 📄 Licença

Este projeto foi desenvolvido para fins educacionais.

---

## 👥 Autores

- Enzo - Desenvolvimento Full Stack

---

## 🎓 Agradecimentos

- **MediaPipe** (Google) - Detecção facial
- **Spring Boot** - Framework backend
- **Expo** - Desenvolvimento mobile simplificado