# Day 34 - Coding Standards and Code Coverage

## Java coding conventions

- use descriptive class, method, and variable names;
- keep methods focused and avoid hidden side effects;
- use package-by-feature or a consistent project package structure;
- use constructor injection for dependencies;
- keep exception handling consistent at the API boundary;
- log only actionable context and never log secrets;
- avoid magic values by naming constants or configuration;
- prefer immutable/local values when they are not changed;
- make code testable by keeping dependencies explicit.

## Project structure

The shopping project keeps controllers, services, repositories, entities, and
test classes in conventional packages. Test classes mirror production package
names and use focused file names ending in `Test`.

## Coverage

JaCoCo is configured in `shopping/pom.xml`. Generate the report:

```powershell
cd "D:\hcl\shopping"
mvn verify
```

Open `shopping/target/site/jacoco/index.html`.

Coverage is evidence of exercised code, not proof of correctness. Review
branch coverage and test intent, especially for validation, exception
handling, and repository interactions.

## Defensive coding checklist

- validate external input at the API boundary;
- reject null/blank required values;
- avoid swallowing exceptions;
- return stable, non-sensitive error messages;
- check resource existence before use;
- keep transaction boundaries close to business operations.
