package com.example.demo;

import com.example.demo.entities.Compte;
import com.example.demo.entities.TypeCompte;
import com.example.demo.repositories.CompteRepository;
import com.example.demo.ws.CompteSoapService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour le service SOAP CompteSoapService
 */
@ExtendWith(MockitoExtension.class)
class SoapServiceTest {

    @Mock
    private CompteRepository compteRepository;

    @InjectMocks
    private CompteSoapService compteSoapService;

    private Compte compte1;
    private Compte compte2;

    @BeforeEach
    void setUp() {
        // Initialisation des comptes de test
        compte1 = new Compte(1L, 1000.0, new Date(), TypeCompte.COURANT);
        compte2 = new Compte(2L, 5000.0, new Date(), TypeCompte.EPARGNE);
    }

    /**
     * Test de la méthode getComptes()
     * Vérifie que tous les comptes sont retournés
     */
    @Test
    void testGetComptes() {
        // Arrange
        List<Compte> comptes = Arrays.asList(compte1, compte2);
        when(compteRepository.findAll()).thenReturn(comptes);

        // Act
        List<Compte> result = compteSoapService.getComptes();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(compte1.getId(), result.get(0).getId());
        assertEquals(compte2.getId(), result.get(1).getId());
        verify(compteRepository, times(1)).findAll();
    }

    /**
     * Test de la méthode getComptes() avec une liste vide
     */
    @Test
    void testGetComptes_WhenEmpty() {
        // Arrange
        when(compteRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<Compte> result = compteSoapService.getComptes();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(compteRepository, times(1)).findAll();
    }

    /**
     * Test de la méthode getCompteById()
     * Vérifie qu'un compte existant est retourné
     */
    @Test
    void testGetCompteById_WhenExists() {
        // Arrange
        when(compteRepository.findById(1L)).thenReturn(Optional.of(compte1));

        // Act
        Compte result = compteSoapService.getCompteById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(1000.0, result.getSolde());
        assertEquals(TypeCompte.COURANT, result.getType());
        verify(compteRepository, times(1)).findById(1L);
    }

    /**
     * Test de la méthode getCompteById()
     * Vérifie que null est retourné pour un compte inexistant
     */
    @Test
    void testGetCompteById_WhenNotExists() {
        // Arrange
        when(compteRepository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Compte result = compteSoapService.getCompteById(999L);

        // Assert
        assertNull(result);
        verify(compteRepository, times(1)).findById(999L);
    }

    /**
     * Test de la méthode createCompte()
     * Vérifie qu'un nouveau compte est créé avec succès
     */
    @Test
    void testCreateCompte() {
        // Arrange
        Compte compteSauvegarde = new Compte(3L, 2000.0, new Date(), TypeCompte.COURANT);

        when(compteRepository.save(any(Compte.class))).thenReturn(compteSauvegarde);

        // Act
        Compte result = compteSoapService.createCompte(2000.0, TypeCompte.COURANT);

        // Assert
        assertNotNull(result);
        assertEquals(3L, result.getId());
        assertEquals(2000.0, result.getSolde());
        assertEquals(TypeCompte.COURANT, result.getType());
        assertNotNull(result.getDateCreation());
        verify(compteRepository, times(1)).save(any(Compte.class));
    }

    /**
     * Test de la méthode createCompte() avec un compte EPARGNE
     */
    @Test
    void testCreateCompte_TypeEpargne() {
        // Arrange
        Compte compteSauvegarde = new Compte(4L, 10000.0, new Date(), TypeCompte.EPARGNE);
        when(compteRepository.save(any(Compte.class))).thenReturn(compteSauvegarde);

        // Act
        Compte result = compteSoapService.createCompte(10000.0, TypeCompte.EPARGNE);

        // Assert
        assertNotNull(result);
        assertEquals(TypeCompte.EPARGNE, result.getType());
        assertEquals(10000.0, result.getSolde());
        verify(compteRepository, times(1)).save(any(Compte.class));
    }

    /**
     * Test de la méthode createCompte() avec un solde négatif
     */
    @Test
    void testCreateCompte_SoldeNegatif() {
        // Arrange
        Compte compteSauvegarde = new Compte(5L, -500.0, new Date(), TypeCompte.COURANT);
        when(compteRepository.save(any(Compte.class))).thenReturn(compteSauvegarde);

        // Act
        Compte result = compteSoapService.createCompte(-500.0, TypeCompte.COURANT);

        // Assert
        assertNotNull(result);
        assertEquals(-500.0, result.getSolde());
        verify(compteRepository, times(1)).save(any(Compte.class));
    }

    /**
     * Test de la méthode deleteCompte()
     * Vérifie qu'un compte existant peut être supprimé
     */
    @Test
    void testDeleteCompte_WhenExists() {
        // Arrange
        when(compteRepository.existsById(1L)).thenReturn(true);
        doNothing().when(compteRepository).deleteById(1L);

        // Act
        boolean result = compteSoapService.deleteCompte(1L);

        // Assert
        assertTrue(result);
        verify(compteRepository, times(1)).existsById(1L);
        verify(compteRepository, times(1)).deleteById(1L);
    }

    /**
     * Test de la méthode deleteCompte()
     * Vérifie que false est retourné pour un compte inexistant
     */
    @Test
    void testDeleteCompte_WhenNotExists() {
        // Arrange
        when(compteRepository.existsById(999L)).thenReturn(false);

        // Act
        boolean result = compteSoapService.deleteCompte(999L);

        // Assert
        assertFalse(result);
        verify(compteRepository, times(1)).existsById(999L);
        verify(compteRepository, never()).deleteById(999L);
    }

    /**
     * Test d'intégration : Créer puis récupérer un compte
     */
    @Test
    void testCreateAndGetCompte() {
        // Arrange
        Compte compteCree = new Compte(6L, 3000.0, new Date(), TypeCompte.COURANT);
        when(compteRepository.save(any(Compte.class))).thenReturn(compteCree);
        when(compteRepository.findById(6L)).thenReturn(Optional.of(compteCree));

        // Act
        Compte created = compteSoapService.createCompte(3000.0, TypeCompte.COURANT);
        Compte retrieved = compteSoapService.getCompteById(6L);

        // Assert
        assertNotNull(created);
        assertNotNull(retrieved);
        assertEquals(created.getId(), retrieved.getId());
        assertEquals(created.getSolde(), retrieved.getSolde());
    }

    /**
     * Test d'intégration : Créer puis supprimer un compte
     */
    @Test
    void testCreateAndDeleteCompte() {
        // Arrange
        Compte compteCree = new Compte(7L, 1500.0, new Date(), TypeCompte.COURANT);
        when(compteRepository.save(any(Compte.class))).thenReturn(compteCree);
        when(compteRepository.existsById(7L)).thenReturn(true);
        doNothing().when(compteRepository).deleteById(7L);

        // Act
        Compte created = compteSoapService.createCompte(1500.0, TypeCompte.COURANT);
        boolean deleted = compteSoapService.deleteCompte(7L);

        // Assert
        assertNotNull(created);
        assertTrue(deleted);
    }
}

