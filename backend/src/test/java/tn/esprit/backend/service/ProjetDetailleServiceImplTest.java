package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl projetDetailleService;

    @Test
    void addProjetDetaille() {
        ProjetDetaille e = new ProjetDetaille();
        when(projetDetailleRepository.save(e)).thenReturn(e);
        assertSame(e, projetDetailleService.addProjetDetaille(e));
        verify(projetDetailleRepository).save(e);
    }

    @Test
    void updateProjetDetaille() {
        ProjetDetaille e = new ProjetDetaille();
        e.setId(1L);
        when(projetDetailleRepository.save(e)).thenReturn(e);
        assertEquals(1L, projetDetailleService.updateProjetDetaille(e).getId());
    }

    @Test
    void deleteProjetDetaille() {
        projetDetailleService.deleteProjetDetaille(1L);
        verify(projetDetailleRepository).deleteById(1L);
    }

    @Test
    void getProjetDetailleById_trouve() {
        ProjetDetaille e = new ProjetDetaille();
        e.setId(1L);
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(e));
        assertEquals(1L, projetDetailleService.getProjetDetailleById(1L).getId());
    }

    @Test
    void getProjetDetailleById_introuvable() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(projetDetailleService.getProjetDetailleById(99L));
    }

    @Test
    void getAllProjetsDetailles() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(new ProjetDetaille(), new ProjetDetaille()));
        assertEquals(2, projetDetailleService.getAllProjetsDetailles().size());
    }

    @Test
    void getProjetDetaillesByProjet() {
        when(projetDetailleRepository.findByProjetId(1L)).thenReturn(List.of(new ProjetDetaille()));
        assertEquals(1, projetDetailleService.getProjetDetaillesByProjet(1L).size());
    }

    @Test
    void assignProjetDetailleToProjet() {
        ProjetDetaille pd = new ProjetDetaille();
        Projet projet = new Projet();
        projet.setId(5L);
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(pd));
        when(projetRepository.findById(5L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(pd)).thenReturn(pd);
        assertEquals(5L, projetDetailleService.assignProjetDetailleToProjet(1L, 5L).getProjet().getId());
    }
}
