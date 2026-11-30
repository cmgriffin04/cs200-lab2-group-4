# Project 4

Run: double-click `run.bat` (needs JDK 17+), or from this folder:

```
javac --release 17 -d out src\*.java
java -cp out MainMenu
```

Everything is saved to the csv files in `data/`, so changes survive a restart. Reports go to `reports/`.

## Logins / test data

- manager id: 121212 (data/managers.csv)
- operator id: 131313 (data/operators.csv)
- provider numbers: 987654321, 234567891, 500000001, 500000002 (data/providers.csv)
- member numbers: 123456789, 345678912, 100000001, 100000002 (suspended) (data/members.csv)
- service codes: 100001, 100002, 100100, 100200, 100300 (data/services.csv)
- dates are MM-DD-YYYY

Class diagram
![Class diagram](ClassDiagram.png)

## Who did what

- Manager/Main skeleton/data store (MainMenu.java, Data.java, Manager.java): parker
- Operator terminal, member/provider management (OperatorTerminal.java): Greyson Reynolds
- Provider terminal, billing, provider directory (ProviderTerminal.java): Madison Walton
- Acme membership updates (AcmeInterface.java): Christian Griffin
