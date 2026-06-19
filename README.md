# JTressette 🃏
> **A Java implementation of the Tressette card game.**

Applicazione desktop sviluppata in Java per simulare fedelmente il tradizionale gioco di carte italiano **Tressette**. Il progetto include il supporto a partite 1vs1 o fino a 4 giocatori contro sfidanti controllati dalla CPU.

---

## Caratteristiche Principali
* **Rispetto del Palo:** Controllo rigido e validazione formale delle mosse tramite Java Stream.
* **Intelligenza Artificiale:** Avversari CPU deterministici integrati nel flusso asincrono dei turni.
* **Effetti Visivi & Audio:** Sistema di animazione a 30 FPS con effetti di trasparenza (`AlphaComposite`), pioggia di carte nei menu e gestione audio a bassa latenza caricata in memoria.
* **Classifica e Profili:** Salvataggio persistente dei progressi (vittorie, sconfitte, livello) su file locale con sistema di caching.

## Architettura e Tecniche Software
Il progetto è stato sviluppato seguendo i canoni dell'Ingegneria del Software:
* **Model-View-Controller (MVC):** Disaccoppiamento totale tra la logica del gioco e la GUI.
* **Design Patterns:** Implementazione dei pattern **Observer** (per la reattività dell'interfaccia agli eventi del motore di gioco) e **Facade** (`GameEngine`).
* **Java Stream API:** Elaborazione fluida e compatta per il filtraggio delle carte e il calcolo dei punteggi.

## Tecnologie Utilizzate
* **Linguaggio:** Java
* **Interfaccia Grafica:** Java Swing / Java2D (`Graphics2D`, `AffineTransform`)
* **Audio:** Java Sound API (`Clip`)
* **IDE di Sviluppo:** Eclipse

---
*Progetto realizzato da Daniele Ritarossi per l'esame di Metodologie di Programmazione.*