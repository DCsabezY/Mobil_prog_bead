# GépNapló

Mobilprogramozás beadandó (Miskolci Egyetem): Android alkalmazás, amellyel mezőgazdasági gépeket és a karbantartásaikat lehet nyilvántartani.

## Funkciók

- **Gépek** (név, típus, üzemóra, szervizintervallum): felvétel, listázás, szerkesztés és törlés. Törölni oldalra húzással is lehet, megerősítés után. Hosszan nyomva fel-le húzva átrendezhetők, és az új sorrend az adatbázisba is elmentődik.
- **Karbantartások** gépenként (dátum, üzemóra, leírás, költség): ugyanígy teljes CRUD. Az oldalra húzásos törlés Snackbarról visszavonható.
- **Szervizfigyelmeztetés:** a gép kártyája kiemelve jelenik meg, ha a következő szerviz 50 üzemórán belül esedékes, vagy már lejárt. A következő szerviz az utolsó karbantartás üzemórája plusz a szervizintervallum. Ezt egyetlen SQL-lekérdezés számolja, LEFT JOIN-nal és MAX-szal.
- Összesítő kártya a karbantartás-képernyőn, a gép összes karbantartási költségével.

## Technológia

- Kotlin, XML layoutok, RecyclerView, MaterialCardView, FloatingActionButton, DialogFragment
- Room 2.x két táblával, 1–N kapcsolattal (idegen kulcs, `ON DELETE CASCADE`). A kódgenerálást a KSP végzi.
- ViewBinding
- Kotlin coroutine-ok (`lifecycleScope`, `suspend` DAO-függvények)
- AndroidX, Material Components, edge-to-edge megjelenítés

## Felépítés

```
hu.ilq2ox.gepnaplo
├── MainActivity            – gépek listája
├── KarbantartasActivity    – egy gép karbantartásai
├── adapter/                – GepAdapter, KarbantartasAdapter
├── data/                   – Gep, Karbantartas (entitások), GepAllapot (lekérdezés-eredmény), DAO-k, AppDatabase
├── dialog/                 – GepDialog, KarbantartasDialog (felvitel és szerkesztés)
├── touch/                  – ItemTouchHelper callback (húzásos törlés és átrendezés)
└── util/                   – formázás (Ft, dátum), Bundle- és inset-segédfüggvények
```
