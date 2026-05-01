# Aplicatie de gestiune pentru un centru de adoptii animale
### Szoboszlai Raul Cristian

## Descriere
Aplicatia gestioneaza animalele aflate intr-un centru de adoptii si isi propune sa oamenii care sunt dispusi
sa adopte un animal de companie. Acest proces se poate realiza direct din aplicatie, cautand
un animal perfect pentru acestia. Aplicația gestionează animalele aflate într-un centru de adopții.

## Obiective
Utilizatorii pot fi:
* Administratori
  * adaugă, modifică și gestionează animalele disponibile prin intermediul unor anunturi de adoptie
* Adoptatori
  * pot vizualiza anunțuri cu animale disponibile spre adoptie si pot depune cereri de centru_adoptie

## Arhitectura
Structura de clase propusa:

![Alt text](documentatie-ghid-utlizare-raport/diagrama_centru-adoptie.png)

Pentru partea de baze de date vom avea:

![Alt text](documentatie-ghid-utlizare-raport/tabele_centru-adoptie.png)


## Functionalitati/Exemple utilizare
Administrator
* adaugă animale noi în baza de date;
* modifică informațiile despre un animal (nume, vârstă, descriere);
* are control asupra anunțurilor de adopție;
* aprobă sau respinge cererile de adopție;
* vizualizează lista cererilor de adopție.

Adoptator
* se autentifică / înregistrează;
* vizualizează animalele disponibile din anunțurile de adopție;
* trimite cerere de adopție;
* verifică statusul cererii sale (acceptată / respinsă).
* filtrează animalele după specie, vârstă, sex etc.;

### Resurse
Markdown Guide, [Online] Available: https://www.markdownguide.org/basic-syntax/ [accesed: Mar 14, 1706]
