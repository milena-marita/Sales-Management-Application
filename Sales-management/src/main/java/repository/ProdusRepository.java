package repository;

import domain.Produs;

import java.util.ArrayList;
import java.util.List;

public class ProdusRepository {
    private final List<Produs> produse = new ArrayList<>();

    public void addProdus(Produs produs) {
        if (produs == null) {
            throw new IllegalArgumentException("Produsul nu poate fi null!");
        }
        if (produs.getNume() == null || produs.getNume().isEmpty()) {
            throw new IllegalArgumentException("Numele produsului nu poate fi null sau gol!");
        }
        if (produs.getPret() < 0) {
            throw new IllegalArgumentException("Prețul trebuie să fie pozitiv!");
        }
        if (produs.getCantitate() < 0) {
            throw new IllegalArgumentException("Cantitatea trebuie să fie pozitivă!");
        }
        produse.add(produs);
    }


    public ProdusRepository() {
        produse.add(new Produs(1, "Laptop", 3000.0, 10));
        produse.add(new Produs(2, "Telefon", 1500.0, 20));
    }

    public List<Produs> findAll() {
        return new ArrayList<>(produse);
    }

    public void updateProdus(Produs produs) {
        for (int i = 0; i < produse.size(); i++) {
            if (produse.get(i).getId() == produs.getId()) {
                produse.set(i, produs);
                break;
            }
        }
    }

    public void deleteProdus(int id) {
        produse.removeIf(produs -> produs.getId() == id);
    }

    public List<Produs> findByNameFragment(String nameFragment) {
        List<Produs> result = new ArrayList<>();
        for (Produs produs : produse) {
            if (produs.getNume().contains(nameFragment)) {
                result.add(produs);
            }
        }
        return result;
    }

    public Produs getProdusById(int id) {
        for (Produs produs : produse) {
            if (produs.getId() == id) {
                return produs;
            }
        }
        return null;
    }
}
