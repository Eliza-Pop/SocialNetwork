Ce am realizat la laboratorul 6 :

Am creat o clasa Page si o clasa Pageable , clasa Page ne returneaza toate elementele de pe o pagina
si numarul lor , clasa Pageable ne returneaza marimea pagii si numarul paginii pentru a ne putea da seama
la ce pagina ne aflam.

Am modificat RepositoryConfig deoarece vom citi din fisierul config.propertis cate elemente pot
fi pe o pagina.

Am adaugat in PrietenieDbRepository si UtilizatoriDbPepository functi care vor crea o lista ce va
fi afisata sub forma de pagini.

In Service apelam aceste functi.

In UI am adaugat functile in meniu , am creat modalitatea de a le apela de la tastatura si am creat
o functie navigare ce ne permite sa mergem inainte si inapoi prin paginile cu elemente , cat si sa
iesim din pagini fara sa fie necesara inchiderea intregului program.