-- PROJET L3 -- Base de donnée d'un hôpital

-- Nettoyage 

DROP TABLE IF EXISTS traitement_historique CASCADE;
DROP TABLE IF EXISTS traitement CASCADE;
DROP TABLE IF EXISTS consultation CASCADE;
DROP TABLE IF EXISTS medecin CASCADE;
DROP TABLE IF EXISTS patient CASCADE;
DROP TABLE IF EXISTS service CASCADE;
DROP VIEW IF EXISTS v_historique_traitements CASCADE;  

-- Table service

CREATE TABLE service (
    id_service SERIAL PRIMARY KEY,
    nom_service VARCHAR(50) UNIQUE NOT NULL,
    localisation VARCHAR(100)
);


-- table medecin

CREATE TABLE medecin (
    id_medecin SERIAL PRIMARY KEY,
    nom_complet VARCHAR(100) NOT NULL,
    specialite VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE,
    id_service INTEGER NOT NULL,
    CONSTRAINT fk_medecin_service
        FOREIGN KEY (id_service)
        REFERENCES service(id_service)
        ON DELETE RESTRICT
);


-- Table patient

CREATE TABLE patient (
    id_patient SERIAL PRIMARY KEY,
    nom_complet VARCHAR(100) NOT NULL,
    num_dossier VARCHAR(20) UNIQUE NOT NULL,
    adresse VARCHAR(150),
    telephone VARCHAR(15),
    date_naissance DATE NOT NULL
);


-- Table consultation

CREATE TABLE consultation (
    id_consultation SERIAL PRIMARY KEY,
    date_heure TIMESTAMP NOT NULL,
    id_patient INTEGER NOT NULL,
    id_medecin INTEGER NOT NULL,
    CONSTRAINT fk_consult_patient
        FOREIGN KEY (id_patient)
        REFERENCES patient(id_patient)
        ON DELETE CASCADE,
    CONSTRAINT fk_consult_medecin
        FOREIGN KEY (id_medecin)
        REFERENCES medecin(id_medecin)
        ON DELETE CASCADE
);


-- Table Traitement

CREATE TABLE traitement (
    id_traitement SERIAL PRIMARY KEY,
    description TEXT NOT NULL,
    dose VARCHAR(50),
    cout NUMERIC CHECK (cout > 0),
    id_consultation INTEGER NOT NULL,
    CONSTRAINT fk_traitement_consultation
        FOREIGN KEY (id_consultation)
        REFERENCES consultation(id_consultation)
        ON DELETE CASCADE
);

-- Données de test

INSERT INTO service (nom_service, localisation) VALUES
('Cardiologie', 'Bâtiment A - Étage 2'),
('Orthodoncie', 'Bâtiment A - Étage 2'),
('Oncologie', 'Bâtiment B - Étage 1'),
('Neurologie', 'Bâtiment A - Étage 1');

INSERT INTO medecin (nom_complet, specialite, email, id_service) VALUES
('Dr Martin Dupont','Cardiologue', 'martin.dupont@hopital.fr', 1),
('Dr Sophie Laurent','Cardiologue', 'sophie.laurent@hopital.fr', 1),
('Dr Julie Moreau','Orthodontiste', 'julie.moreau@hopital.fr', 2),
('Dr Lucas Bertrand', 'Orthodontiste', 'lucas.bertrand@hopital.fr', 2), 
('Dr Thomas Garnier','Oncologue',  'thomas.garnier@hopital.fr', 3),
('Dr Clara Rousseau','Neurologue', 'clara.rousseau@hopital.fr', 4),
('Dr Noah Girard','Neurologue', 'noah.girard@hopital.fr', 4);

INSERT INTO patient (nom_complet, num_dossier, adresse, telephone, date_naissance) VALUES
('Alice Potereau', 'DOSS001', '10 rue de Paris', '0612345678', '1998-05-12'),
('Lucas Petit', 'DOSS002', '22 avenue Victor Hugo', '0698765432', '2010-09-03'),
('Emma Dubois','DOSS003', '5 bd des Italiens, Angers','0623456789', '1985-11-20'),
('Noah Girard','DOSS004', '12 impasse des Lilas, Cholet', '0789123456', '2005-03-15'),
('Léa Rousseau','DOSS005', '8 rue des Roses, Saumur', '0656789123', '1992-07-08'),
('Théo Bernard', 'DOSS006', '15 pl. du Marché, Angers','0609876543', '1978-04-25');

INSERT INTO consultation (date_heure, id_patient, id_medecin) VALUES
('2026-01-10 09:30:00', 1, 1),    
('2026-01-11 10:00:00', 2, 3),  
('2026-01-12 14:15:00', 3, 5),   
('2026-01-13 11:45:00', 4, 7),  
('2026-01-14 16:30:00', 5, 2),   
('2026-01-15 09:00:00', 6, 6),    
('2026-01-16 13:30:00', 1, 4);  


INSERT INTO traitement (description, dose, cout, id_consultation) VALUES
('Antihypertenseur', '1 cp/jour', 25.50, 1),
('Appareil dentaire enfant', 'Port continu',  450.00, 2),
('Chimiothérapie cycle 1', 'IV hebdo', 1200.00, 3),
('Anticonvulsivant', '2 cp/jour', 38.00, 4),
('Bêta-bloquant', '1 cp matin', 32.00, 5),
('Immunothérapie', 'IV mensuelle', 1800.00, 6),
('Statine', '1 cp soir', 45.00, 1),
('Paracétamol', '500 mg x3/jour', 5.50, 7),
('Antalgique opioïde', '10 mg x2/jour', 65.00, 3);

SELECT * FROM patient;
SELECT * FROM consultation;
SELECT p.nom_complet AS patient,
       m.nom_complet AS medecin,
       c.date_heure
FROM consultation c
JOIN patient p ON c.id_patient = p.id_patient
JOIN medecin m ON c.id_medecin = m.id_medecin;
SELECT * FROM patient;

-- Table d'historique pour les traitements

CREATE TABLE IF NOT EXISTS public.traitement_historique (
    id_historique SERIAL PRIMARY KEY,
    id_traitement INT NOT NULL,
    id_consultation INT,
    description TEXT,
    dose VARCHAR(50),
    cout NUMERIC,
    action VARCHAR(10),  -- qui peuvent être 'INSERT', 'UPDATE', 'DELETE'
    date_action TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Trigger : création de l'historique pour les traitements

CREATE OR REPLACE FUNCTION public.historiser_traitement()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO public.traitement_historique(
            id_traitement, id_consultation, description, dose, cout, action
        ) VALUES (
            NEW.id_traitement, NEW.id_consultation, NEW.description, NEW.dose, NEW.cout, 'INSERT'
        );
        RETURN NEW;
    ELSIF TG_OP = 'UPDATE' THEN
        INSERT INTO public.traitement_historique(
            id_traitement, id_consultation, description, dose, cout, action
        ) VALUES (
            NEW.id_traitement, NEW.id_consultation, NEW.description, NEW.dose, NEW.cout, 'UPDATE'
        );
        RETURN NEW;
    ELSIF TG_OP = 'DELETE' THEN
        INSERT INTO public.traitement_historique(
            id_traitement, id_consultation, description, dose, cout, action
        ) VALUES (
            OLD.id_traitement, OLD.id_consultation, OLD.description, OLD.dose, OLD.cout, 'DELETE'
        );
        RETURN OLD;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- Table d'historique pour les traitements

CREATE TABLE IF NOT EXISTS public.traitement_historique (
    id_historique SERIAL PRIMARY KEY,
    id_traitement INT NOT NULL,
    id_consultation INT,
    description TEXT,
    dose VARCHAR(50),
    cout NUMERIC,
    action VARCHAR(10), 
    date_action TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Trigger pour mettre en historique les traitements
CREATE OR REPLACE FUNCTION public.historiser_traitement()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO public.traitement_historique(
            id_traitement, id_consultation, description, dose, cout, action
        ) VALUES (
            NEW.id_traitement, NEW.id_consultation, NEW.description, NEW.dose, NEW.cout, 'INSERT'
        );
        RETURN NEW;
    ELSIF TG_OP = 'UPDATE' THEN
        INSERT INTO public.traitement_historique(
            id_traitement, id_consultation, description, dose, cout, action
        ) VALUES (
            NEW.id_traitement, NEW.id_consultation, NEW.description, NEW.dose, NEW.cout, 'UPDATE'
        );
        RETURN NEW;
    ELSIF TG_OP = 'DELETE' THEN
        INSERT INTO public.traitement_historique(
            id_traitement, id_consultation, description, dose, cout, action
        ) VALUES (
            OLD.id_traitement, OLD.id_consultation, OLD.description, OLD.dose, OLD.cout, 'DELETE'
        );
        RETURN OLD;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- Trigger attaché à la table traitement

DROP TRIGGER IF EXISTS trg_traitement_historique ON public.traitement;
CREATE TRIGGER trg_traitement_historique
AFTER INSERT OR UPDATE OR DELETE
ON public.traitement
FOR EACH ROW
EXECUTE FUNCTION public.historiser_traitement();

CREATE OR REPLACE VIEW v_historique_traitements AS
SELECT
    h.id_historique,
    h.id_traitement,
    h.id_consultation,
    c.date_heure AS date_consultation,
    h.description,
    h.dose,
    h.cout,
    h.action,
    h.date_action
FROM traitement_historique h
LEFT JOIN consultation c 
    ON c.id_consultation = h.id_consultation
ORDER BY h.date_action DESC;


