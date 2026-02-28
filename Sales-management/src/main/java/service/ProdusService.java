package service;

import domain.Produs;
import repository.ProdusDBRepository;

import java.util.List;

public class ProdusService {
    private final ProdusDBRepository produsRepository;

    public ProdusService(ProdusDBRepository produsRepository) {
        this.produsRepository = produsRepository;
    }

    public List<Produs> getProduseDisponibile() {
        return produsRepository.findAll();
    }

    public List<Produs> searchProdusByName(String nameFragment) {
        return produsRepository.findByNameFragment(nameFragment);
    }

    public Produs getProdusById(int id) {
        return produsRepository.findById(id);
    }

    public void scadeStoc(Produs produs, int cantitate) {
        produs.setCantitate(produs.getCantitate() - cantitate);
        produsRepository.updateProdus(produs);
    }
}
