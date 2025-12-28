# Service Web SOAP - Gestion de Comptes Bancaires

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.0.0-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Apache CXF](https://img.shields.io/badge/Apache_CXF-4.0.0-D22128?style=for-the-badge&logo=apache&logoColor=white)

Une application complète démontrant la mise en œuvre d'un service web SOAP robuste utilisant Spring Boot, JAX-WS et Apache CXF. Ce projet illustre la gestion de comptes bancaires à travers une architecture orientée services.

## 📋 Table des Matières
- [Technologies](#-technologies)
- [Fonctionnalités](#-fonctionnalités)
- [Prérequis](#-prérequis)
- [Installation et Démarrage](#-installation-et-démarrage)
- [Documentation de l'API SOAP](#-documentation-de-lapi-soap)
- [Structure du Projet](#-structure-du-projet)
- [Tests](#-tests)
- [Auteur](#-auteur)

## 🛠 Technologies

*   **Langage :** Java 17
*   **Framework :** Spring Boot 3.0.0
*   **Service Web :** Apache CXF 4.0.0 (JAX-WS)
*   **Base de Données :** H2 Database (In-Memory)
*   **ORM :** Spring Data JPA
*   **Format de Données :** XML / SOAP

## ✨ Fonctionnalités

Le service web expose les opérations suivantes pour la gestion des comptes :

1.  **Consultation de comptes :** Récupération de la liste complète des comptes.
2.  **Recherche par ID :** Obtention des détails d'un compte spécifique.
3.  **Création de compte :** Ajout d'un nouveau compte avec solde initial et type.
4.  **Suppression de compte :** Retrait d'un compte du système.

Types de comptes supportés : `COURANT`, `EPARGNE`.

## ⚙ Prérequis

Avant de commencer, assurez-vous d'avoir installé :
*   **Java JDK 17** ou supérieur
*   **Maven 3.6** ou supérieur
*   **Git**

## 🚀 Installation et Démarrage

1.  **Cloner le dépôt**
    ```bash
    git clone https://github.com/yasserbenhadda/TP-13-Web-Service-SOAP-avec-JAX-WS-et-Spring-Boot.git
    cd TP-13-Web-Service-SOAP-avec-JAX-WS-et-Spring-Boot
    ```

2.  **Compiler le projet**
    ```bash
    mvn clean install
    ```

3.  **Démarrer l'application**
    ```bash
    mvn spring-boot:run
    ```

L'application sera accessible à l'adresse : `http://localhost:8080`

## 📚 Documentation de l'API SOAP

### Point de terminaison (Endpoint)
*   **WSDL :** `http://localhost:8080/services/BanqueWS?wsdl`

### Exemples de Requêtes

#### Créer un Compte
**Requête :**
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:ws="http://ws.demo.example.com/">
   <soapenv:Header/>
   <soapenv:Body>
      <ws:createCompte>
         <solde>5000.0</solde>
         <type>COURANT</type>
      </ws:createCompte>
   </soapenv:Body>
</soapenv:Envelope>
```

#### Consulter un Compte
**Requête :**
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:ws="http://ws.demo.example.com/">
   <soapenv:Header/>
   <soapenv:Body>
      <ws:getCompteById>
         <id>1</id>
      </ws:getCompteById>
   </soapenv:Body>
</soapenv:Envelope>
```

## 📂 Structure du Projet

```mermaid
graph TD
    A[src/main/java] --> B[com.example.demo]
    B --> C[config]
    B --> D[entities]
    B --> E[repositories]
    B --> F[ws]
    C --> C1[CxfConfig.java]
    D --> D1[Compte.java]
    D --> D2[TypeCompte.java]
    E --> E1[CompteRepository.java]
    F --> F1[CompteSoapService.java]
```

## 🧪 Tests

Exécuter la suite de tests unitaires et d'intégration :

```bash
mvn test
```

## 👤 Auteur

**Yasser Benhadda**
*   GitHub : [@yasserbenhadda](https://github.com/yasserbenhadda)

