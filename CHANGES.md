# Changes from the original submission

| Area | Before | Now |
|---|---|---|
| Saved data | Only Admin and Customer accounts were in MySQL; requests, stock and history were lost on exit | Requests, blood stock and the activity log are saved in MySQL and reloaded at start-up |
| Passwords | Plain text | Salted PBKDF2 hashes |
| DB password | Hard-coded in `DBConnection.java` | Read from `config.properties` (not committed to GitHub) |
| Admin registration | Open to anyone | Needs the admin registration key from `config.properties` |
| Input validation | Blood group and positive numbers only | Names, cities, usernames, passwords (with confirmation), age 18-100, units 1-20, Y/N answers |
| Database failures | Memory changed regardless | Database is changed first (in a transaction); memory is updated only if it succeeds |
| Reporting | Search by blood group | Search by blood group and optional city (BST), plus an admin Summary Report |
| Setup | Tables created by hand | Tables are created automatically on first start |
| Request storage | Fixed array of 500 | Array that grows automatically |

Data structures unchanged: Linked List (stock), BST (stock index), Queue (pending requests), Stack (activity history).
