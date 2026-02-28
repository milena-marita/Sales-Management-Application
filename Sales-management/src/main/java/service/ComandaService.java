package service;

import domain.Comanda;
import repository.ComandaDBRepository;

import java.util.List;

public class ComandaService {
    private final ComandaDBRepository comandaRepository;

    public ComandaService(ComandaDBRepository comandaRepository) {
        this.comandaRepository = comandaRepository;
    }

    public List<Comanda> getComenziPlasate() {
        return comandaRepository.findAll();
    }

    public void plaseazaComanda(Comanda comanda) {
        comandaRepository.addComanda(comanda);
    }

    public void stergeComanda(int idComanda) {
        comandaRepository.deleteComanda(idComanda);
    }

    public void actualizeazaComanda(Comanda comanda) {
        comandaRepository.updateComanda(comanda);
    }
}
