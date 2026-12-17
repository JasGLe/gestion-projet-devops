package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;

    @Mock
    EntrepriseRepository entrepriseRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl equipeService;

    @Test
    void addEquipe() {
        Equipe e = new Equipe();
        when(equipeRepository.save(e)).thenReturn(e);
        assertSame(e, equipeService.addEquipe(e));
        verify(equipeRepository).save(e);
    }

    @Test
    void updateEquipe() {
        Equipe e = new Equipe();
        e.setId(1L);
        when(equipeRepository.save(e)).thenReturn(e);
        assertEquals(1L, equipeService.updateEquipe(e).getId());
    }

    @Test
    void deleteEquipe() {
        equipeService.deleteEquipe(1L);
        verify(equipeRepository).deleteById(1L);
    }

    @Test
    void getEquipeById_trouve() {
        Equipe e = new Equipe();
        e.setId(1L);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));
        assertEquals(1L, equipeService.getEquipeById(1L).getId());
    }

    @Test
    void getEquipeById_introuvable() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(equipeService.getEquipeById(99L));
    }

    @Test
    void getAllEquipes() {
        when(equipeRepository.findAll()).thenReturn(List.of(new Equipe(), new Equipe()));
        assertEquals(2, equipeService.getAllEquipes().size());
    }

    @Test
    void getEquipesByEntreprise() {
        when(equipeRepository.findByEntrepriseId(1L)).thenReturn(List.of(new Equipe()));
        assertEquals(1, equipeService.getEquipesByEntreprise(1L).size());
    }

    @Test
    void assignEquipeToEntreprise() {
        Equipe equipe = new Equipe();
        Entreprise entreprise = new Entreprise();
        entreprise.setId(2L);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(equipe)).thenReturn(equipe);
        assertEquals(2L, equipeService.assignEquipeToEntreprise(1L, 2L).getEntreprise().getId());
    }

    @Test
    void assignEquipeToProjet() {
        Equipe equipe = new Equipe();
        equipe.setProjets(new ArrayList<>());
        Projet projet = new Projet();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);
        assertTrue(equipeService.assignEquipeToProjet(1L, 3L).getProjets().contains(projet));
    }
}
