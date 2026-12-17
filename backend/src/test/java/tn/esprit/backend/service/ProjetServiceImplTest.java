package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl projetService;

    @Test
    void addProjet() {
        Projet e = new Projet();
        when(projetRepository.save(e)).thenReturn(e);
        assertSame(e, projetService.addProjet(e));
        verify(projetRepository).save(e);
    }

    @Test
    void updateProjet() {
        Projet e = new Projet();
        e.setId(1L);
        when(projetRepository.save(e)).thenReturn(e);
        assertEquals(1L, projetService.updateProjet(e).getId());
    }

    @Test
    void deleteProjet() {
        projetService.deleteProjet(1L);
        verify(projetRepository).deleteById(1L);
    }

    @Test
    void getProjetById_trouve() {
        Projet e = new Projet();
        e.setId(1L);
        when(projetRepository.findById(1L)).thenReturn(Optional.of(e));
        assertEquals(1L, projetService.getProjetById(1L).getId());
    }

    @Test
    void getProjetById_introuvable() {
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(projetService.getProjetById(99L));
    }

    @Test
    void getAllProjets() {
        when(projetRepository.findAll()).thenReturn(List.of(new Projet(), new Projet()));
        assertEquals(2, projetService.getAllProjets().size());
    }
}
