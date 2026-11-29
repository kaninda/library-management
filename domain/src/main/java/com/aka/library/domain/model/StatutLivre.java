package com.aka.library.domain.model;

public enum StatutLivre {
    DISPONIBLE {
        @Override public boolean peutEtreEmprunte() { return true;  }
        @Override public boolean peutEtreRendu()    { return false; }
        @Override public boolean peutEtreRetire()   { return true;  }
    },
    EMPRUNTE {
        @Override public boolean peutEtreEmprunte() { return false;  }
        @Override public boolean peutEtreRendu()    { return true; }
        @Override public boolean peutEtreRetire()   { return false;  }
    },
    RETIRE {
        @Override public boolean peutEtreEmprunte() { return false;  }
        @Override public boolean peutEtreRendu()    { return false; }
        @Override public boolean peutEtreRetire()   { return false;  }
    };

    // Règles métier portées par l'enum lui-même
    public abstract boolean peutEtreEmprunte();
    public abstract boolean peutEtreRendu();
    public abstract boolean peutEtreRetire();
}
