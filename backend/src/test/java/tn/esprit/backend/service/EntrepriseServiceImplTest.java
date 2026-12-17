package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl entrepriseService;

    @Test
    void addEntreprise() {
        Entreprise e = new Entreprise();
        when(entrepriseRepository.save(e)).thenReturn(e);
        assertSame(e, entrepriseService.addEntreprise(e));
        verify(entrepriseRepository).save(e);
    }

    @Test
    void updateEntreprise() {
        Entreprise e = new Entreprise();
        e.setId(1L);
        when(entrepriseRepository.save(e)).thenReturn(e);
        assertEquals(1L, entrepriseService.updateEntreprise(e).getId());
    }

    @Test
    void deleteEntreprise() {
        entrepriseService.deleteEntreprise(1L);
        verify(entrepriseRepository).deleteById(1L);
    }

    @Test
    void getEntrepriseById_trouve() {
        Entreprise e = new Entreprise();
        e.setId(1L);
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(e));
        assertEquals(1L, entrepriseService.getEntrepriseById(1L).getId());
    }

    @Test
    void getEntrepriseById_introuvable() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(entrepriseService.getEntrepriseById(99L));
    }

    @Test
    void getAllEntreprises() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(new Entreprise(), new Entreprise()));
        assertEquals(2, entrepriseService.getAllEntreprises().size());
    }
}
