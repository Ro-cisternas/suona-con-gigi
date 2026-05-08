# SuonaConGigi 🎸

Piattaforma Full Stack per la gestione di eventi musicali e forum della community.

## ✨ Contributors

<table>
  <tr>
    <td align="center">
      <a href="https://github.com/FerdinandoMirante">
        <img src="https://github.com/FerdinandoMirante.png?size=100" width="100px;" alt="FerdinandoMirante"/><br />
        <b>Ferdinando Mirante</b>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/maram-aouini">
        <img src="https://github.com/maram-aouini.png" width="100px;" alt="maram-aouini"/><br />
        <b>Maram Aouini</b>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/AndreaPose">
        <img src="https://github.com/AndreaPose.png?size=100" width="100px;" alt="AndreaPose"/><br />
        <b>Andrea Lino Posenato</b>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/Ro-cisternas">
        <img src="https://github.com/Ro-cisternas.png?size=100" width="100px;" alt="Ro-cisternas"/><br />
        <b>Roxana Cisternas</b>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/gabrimottazz">
        <img src="https://github.com/gabrimottazz.png?size=100" width="100px;" alt="gabrimottazz"/><br />
        <b>Gabriele Motta</b>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/FrancescoDB02">
        <img src="https://github.com/FrancescoDB02.png?size=100" width="100px;" alt="FrancescoDB02"/><br />
        <b>Francesco De Bellis</b>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/valerio1000">
        <img src="https://github.com/valerio1000.png?size=100" width="100px;" alt="valerio1000"/><br />
        <b>Valerio Bartoli</b>
      </a>
    </td>
  </tr>
</table>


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
