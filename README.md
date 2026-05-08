# SuonaConGigi 🎸

Piattaforma Full Stack per la gestione di eventi musicali e forum della community.

## 🚀 Tecnologie utilizzate
- **Backend**: Java / Spring Boot / Maven
- **Frontend**: Angular 
- **Database**: PostgreSQL (o il tuo specifico)
- **Sicurezza**: JWT (JSON Web Token)

## ⚠️ Nota sul Database
Il sistema di **bootstrap automatico del database è attualmente disattivo**. 
Per avviare correttamente l'applicazione:
1. Assicurati di avere un database attivo.
2. Configura le credenziali nel file di configurazione (es. `application.properties` o `.env`).
3. Importa manualmente lo schema se necessario.

## 🛠️ Installazione rapida

### Backend (Spring Boot)
```bash
cd suonacongigibackend
mvn clean install
mvn spring-boot:run
```

### Frontend (Angular)
```bash
cd suonacongigifrontend
npm install
ng serve
```
