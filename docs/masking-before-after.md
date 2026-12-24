# Masking evidence: before and after

The "before" people are invented for this lab. This file is written by `scripts/mask_data.py`.

## customer1

| Field | Before | After | Technique |
| --- | --- | --- | --- |
| full_name | `Sample Person Alpha` | `Customer ffcbb619` | Substitution with a keyed token |
| national_id | `1000000019` | `1*******19` | Partial masking: keep first digit and last 2 |
| mobile | `+966500000117` | `+9665******17` | Partial masking: keep +9665 and last 2 |
| email | `alpha.person@example.com` | `user_3a7934f3@example.com` | Substitution with a keyed token on a reserved test domain |
| iban | `SA0000000000000000001101` | `SA******************1101` | Partial masking: keep SA and last 4 |

## customer2

| Field | Before | After | Technique |
| --- | --- | --- | --- |
| full_name | `Sample Person Bravo` | `Customer 1f0359c8` | Substitution with a keyed token |
| national_id | `2000000028` | `2*******28` | Partial masking: keep first digit and last 2 |
| mobile | `+966500000226` | `+9665******26` | Partial masking: keep +9665 and last 2 |
| email | `bravo.person@example.com` | `user_439b82e6@example.com` | Substitution with a keyed token on a reserved test domain |
| iban | `SA0000000000000000002202` | `SA******************2202` | Partial masking: keep SA and last 4 |

## customer3

| Field | Before | After | Technique |
| --- | --- | --- | --- |
| full_name | `Sample Person Charlie` | `Customer d4fc411d` | Substitution with a keyed token |
| national_id | `1000000037` | `1*******37` | Partial masking: keep first digit and last 2 |
| mobile | `+966500000335` | `+9665******35` | Partial masking: keep +9665 and last 2 |
| email | `charlie.person@example.com` | `user_2e2d6fdb@example.com` | Substitution with a keyed token on a reserved test domain |
| iban | `SA0000000000000000003303` | `SA******************3303` | Partial masking: keep SA and last 4 |
