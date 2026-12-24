# Bank CI Lab

A small funds transfer app with a GitHub Actions pipeline that tests it with Postman/Newman and Selenium/TestNG, then blocks bad changes with a quality gate.

| Objective | Where it is |
| --- | --- |
| 1. CI on every commit to main, and nightly | `.github/workflows/ci.yml`, the `on:` section |
| 2. API suite, JUnit XML artefact | `postman/`, job "2 API tests", artefact `api-junit-xml` |
| 3. UI suite on Docker Compose, Allure report | `ui-tests/`, `docker-compose.yml`, job "3 UI tests", artefact `allure-html-report` |
| 4. Gate at 95% pass rate and 70% coverage | `scripts/quality_gate.py`, job "4 Quality gate" |
| 5. Masked data and PDPL | `scripts/mask_data.py`, `docs/masking-pdpl.md`, artefact `masking-evidence` |

## 1. Put it on GitHub

In Terminal, from inside this folder:

```bash
brew install gh
gh auth login --web --git-protocol https --scopes workflow
git init -b main
git add .
git commit -m "Bank CI lab"
gh repo create bank-ci-lab --public --source=. --push
```

Open the repository on GitHub and click **Actions**. The first run has already started. Wait for all five jobs to go green.

Keep the repository public: on a free GitHub account, step 2 does not work on private ones.

## 2. Make the gate block merges

1. In the repository, open **Settings > Rules > Rulesets > New ruleset > New branch ruleset**.
2. Name it `main`, and set **Enforcement status** to **Active**.
3. Under **Target branches**, choose **Add target > Include default branch**.
4. Tick **Require status checks to pass**, click **Add checks**, and add `4 Quality gate`.
5. Click **Create**.

After this, changes to `main` go through a pull request, and a red gate disables the merge button.

## 3. Prove it blocks a deliberate failure

1. On GitHub, open `app/src/main/java/com/trainingbank/TransferService.java` and click the pencil.
2. Find the "LAB OBJECTIVE 4" comment. On the line below it, change `< 0` to `< -1`. The insufficient funds check now never triggers.
3. Click **Commit changes**, choose **Create a new branch and start a pull request**, then create the pull request.
4. Wait for the run. Job 4 goes red with a pass rate of about 89%, and job 5 (Release candidate) is skipped. The merge button is blocked.
5. Take your screenshots, then close the pull request without merging.

One failed check out of 65 is still 98.5%, so it would pass a 95% gate. This bug breaks seven checks across all three suites.

## 4. Evidence to capture

| Objective | Screenshot |
| --- | --- |
| 1 | The green run, and the `schedule` lines in `ci.yml` |
| 2 | The Newman table in job 2, and `api-junit-xml` in the Artifacts list |
| 3 | The Allure report: download `allure-html-report`, unzip, open `index.html` |
| 4 | The red gate summary, and the pull request with its merge button blocked |
| 5 | `docs/masking-before-after.md`, with `docs/masking-pdpl.md` as the write-up |

The nightly run starts at 02:17 Riyadh time. It appears in Actions the next morning with the label "Scheduled". GitHub can start it late.

## Run it on your own computer

Without Docker, using your own Chrome (needs Java 17+, Maven, Node and Python 3):

```bash
scripts/run-local.sh
```

To see the app itself, after that script has built it:

```bash
java -jar app/target/bank-app.jar
```

Open http://localhost:8080 and log in as `customer1` with PIN `1234`.

To run the API tests in the Postman app, keep the app running, import both files from `postman/`, select the "Training Bank local" environment, and run the whole collection in order. Use the Postman desktop app, because it has to reach your own computer.
