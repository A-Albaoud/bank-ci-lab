# Objective 5: test data masking and the PDPL

The before and after values are in [masking-before-after.md](masking-before-after.md). The pipeline regenerates that file on every run and uploads it as the `masking-evidence` artefact.

## Techniques used

| Field | Technique | Why this one |
| --- | --- | --- |
| Full name | Substitution with a keyed token (HMAC-SHA256) | Tests need a name to display, not a real one |
| National ID | Partial masking, keeps the first digit and last 2 | Keeps the length and the 1 (citizen) or 2 (resident) prefix |
| Mobile | Partial masking, keeps +9665 and last 2 | Still looks like a Saudi mobile number |
| Email | Substitution with a keyed token at example.com | example.com is reserved, so no test email can reach a real person |
| IBAN | Partial masking, keeps SA and last 4 | Matches how banks show account numbers on screen |

If no `MASKING_KEY` secret is set, the script uses a random key and throws it away, so the tokens cannot be recomputed later.

## How this relates to the PDPL

Saudi Personal Data Protection Law, Royal Decree M/19 as amended by M/148:

| PDPL article | What it says, in short | What this lab does |
| --- | --- | --- |
| Article 1(4) | Personal data is anything that can identify a person, including names, ID numbers, contact numbers and bank account numbers | All five fields count as personal data, so all five are masked |
| Article 11(3) | Use only the minimum personal data the purpose needs | Testing a transfer does not need real identities, so the app only receives masked values |
| Article 19 | Controllers must take organisational, administrative and technical measures to protect personal data | Masking is an automatic pipeline step, and the build fails if an original value is found in the masked file |

SDAIA, the regulator, also publishes a guideline on destruction, anonymisation and pseudonymisation, which lists data masking among its example techniques.

## Limits

- Masking here is closer to pseudonymisation than to full anonymisation. The last digits and the usernames stay, so someone holding the original table could match rows. With real customers, the masked file should still be treated as personal data.
- The "before" people are invented. A real "before" file must never be committed to a repository.
- This is coursework, not legal advice.

## Sources

- PDPL text (Ministry of Investment copy): https://misa.gov.sa/app/uploads/2025/08/PersonalDataProtectionLaw.pdf
- Summary of the SDAIA guideline (Clyde & Co): https://www.clydeco.com/en/insights/2024/09/saudi-arabia-s-personal-data-protection-law-become
