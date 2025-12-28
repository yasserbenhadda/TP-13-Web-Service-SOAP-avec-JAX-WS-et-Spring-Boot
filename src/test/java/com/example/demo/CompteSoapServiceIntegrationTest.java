package com.example.demo;

import com.example.demo.entities.Compte;
import com.example.demo.entities.TypeCompte;
import com.example.demo.repositories.CompteRepository;
import com.example.demo.ws.CompteSoapService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'intégration pour le service SOAP CompteSoapService
 * Ces tests utilisent la vraie base de données H2 en mémoire
 */
@SpringBootTest
@Transactional
@ActiveProfiles("test")
class CompteSoapServiceIntegrationTest {

    @Autowired
    private CompteSoapService compteSoapService;

    @Autowired
    private CompteRepository compteRepository;

    @BeforeEach
    void setUp() {
        // Nettoyer la base de données avant chaque test
        compteRepository.deleteAll();
    }

    /**
     * Test d'intégration : Créer un compte et le récupérer
     */
    @Test
    void testCreateAndRetrieveCompte() {
        // Arrange & Act
        Compte created = compteSoapService.createCompte(1000.0, TypeCompte.COURANT);

        // Assert
        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals(1000.0, created.getSolde());
        assertEquals(TypeCompte.COURANT, created.getType());
        assertNotNull(created.getDateCreation());

        // Vérifier qu'on peut le récupérer
        Compte retrieved = compteSoapService.getCompteById(created.getId());
        assertNotNull(retrieved);
        assertEquals(created.getId(), retrieved.getId());
        assertEquals(created.getSolde(), retrieved.getSolde());
    }

    /**
     * Test d'intégration : Créer plusieurs comptes et les lister
     */
    @Test
    void testCreateMultipleComptesAndList() {
        // Arrange & Act
        compteSoapService.createCompte(1000.0, TypeCompte.COURANT);
        compteSoapService.createCompte(5000.0, TypeCompte.EPARGNE);
        compteSoapService.createCompte(2000.0, TypeCompte.COURANT);

        // Assert
        List<Compte> comptes = compteSoapService.getComptes();
        assertNotNull(comptes);
        assertEquals(3, comptes.size());
    }

    /**
     * Test d'intégration : Supprimer un compte
     */
    @Test
    void testDeleteCompte() {
        // Arrange
        Compte compte = compteSoapService.createCompte(1500.0, TypeCompte.COURANT);
        assertNotNull(compte);
        Long compteId = compte.getId();

        // Act
        boolean deleted = compteSoapService.deleteCompte(compteId);

        // Assert
        assertTrue(deleted);

        // Vérifier que le compte n'existe plus
        Compte retrieved = compteSoapService.getCompteById(compteId);
        assertNull(retrieved);
    }

    /**
     * Test d'intégration : Supprimer un compte inexistant
     */
    @Test
    void testDeleteNonExistentCompte() {
        // Act
        boolean deleted = compteSoapService.deleteCompte(999L);

        // Assert
        assertFalse(deleted);
    }

    /**
     * Test d'intégration : Créer des comptes de différents types
     */
    @Test
    void testCreateComptesWithDifferentTypes() {
        // Act
        Compte courant = compteSoapService.createCompte(1000.0, TypeCompte.COURANT);
        Compte epargne = compteSoapService.createCompte(5000.0, TypeCompte.EPARGNE);

        // Assert
        assertNotNull(courant);
        assertNotNull(epargne);
        assertEquals(TypeCompte.COURANT, courant.getType());
        assertEquals(TypeCompte.EPARGNE, epargne.getType());

        List<Compte> comptes = compteSoapService.getComptes();
        assertEquals(2, comptes.size());
    }

    /**
     * Test d'intégration : Créer un compte avec un solde négatif
     */
    @Test
    void testCreateCompteWithNegativeBalance() {
        // Act
        Compte compte = compteSoapService.createCompte(-500.0, TypeCompte.COURANT);

        // Assert
        assertNotNull(compte);
        assertEquals(-500.0, compte.getSolde());
    }

    /**
     * Test d'intégration : Créer un compte avec un solde zéro
     */
    @Test
    void testCreateCompteWithZeroBalance() {
        // Act
        Compte compte = compteSoapService.createCompte(0.0, TypeCompte.COURANT);

        // Assert
        assertNotNull(compte);
        assertEquals(0.0, compte.getSolde());
    }

    /**
     * Test d'intégration : Scénario complet
     * Créer, lister, récupérer et supprimer des comptes
     */
    @Test
    void testCompleteScenario() {
        // 1. Créer des comptes
        Compte compte1 = compteSoapService.createCompte(1000.0, TypeCompte.COURANT);
        Compte compte2 = compteSoapService.createCompte(2000.0, TypeCompte.EPARGNE);
        Compte compte3 = compteSoapService.createCompte(3000.0, TypeCompte.COURANT);

        // 2. Vérifier qu'ils sont tous créés
        List<Compte> comptesInitiaux = compteSoapService.getComptes();
        assertEquals(3, comptesInitiaux.size());

        // 3. Récupérer un compte spécifique
        Compte retrieved = compteSoapService.getCompteById(compte2.getId());
        assertNotNull(retrieved);
        assertEquals(2000.0, retrieved.getSolde());
        assertEquals(TypeCompte.EPARGNE, retrieved.getType());

        // 4. Supprimer un compte
        boolean deleted = compteSoapService.deleteCompte(compte1.getId());
        assertTrue(deleted);

        // 5. Vérifier qu'il ne reste que 2 comptes
        List<Compte> comptesApresSupp = compteSoapService.getComptes();
        assertEquals(2, comptesApresSupp.size());

        // 6. Vérifier que le compte supprimé n'existe plus
        Compte deletedCompte = compteSoapService.getCompteById(compte1.getId());
        assertNull(deletedCompte);
    }

    /**
     * Test d'intégration : Vérifier la persistance de la date de création
     */
    @Test
    void testDateCreationPersistence() {
        // Act
        Compte compte = compteSoapService.createCompte(1000.0, TypeCompte.COURANT);
        Date dateCreation = compte.getDateCreation();

        // Assert
        assertNotNull(dateCreation);

        // Récupérer le compte et vérifier que la date est toujours là
        Compte retrieved = compteSoapService.getCompteById(compte.getId());
        assertNotNull(retrieved.getDateCreation());
        assertEquals(dateCreation, retrieved.getDateCreation());
    }
}

