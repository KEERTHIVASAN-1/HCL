# Day 32 - JUnit 5 and Mockito

## Objective

Practice test structure, assertions, lifecycle annotations, parameterized
tests, mocks, stubbing, behavior verification, and argument captors.

## Implemented examples

The shopping project contains:

- `CartItemTest`: lifecycle hooks, grouped assertions, and parameterized
  quantity tests;
- `ShoppingServiceTest`: Mockito mocks, stubbing, interaction verification,
  `verifyNoInteractions`, and an `ArgumentCaptor`.

## Run

```powershell
cd "D:\hcl\shopping"
mvn test
```

## Review questions

1. Which assertions communicate intent better than several separate
   `assertEquals` calls?
2. Which lifecycle hook is appropriate for per-test setup?
3. Which test proves that invalid input fails before repository calls?
4. What does the argument captor verify that a simple `any(CartItem.class)`
   matcher cannot prove?

## AI review check

If Copilot generates a mock test, verify that:

- the mock is for a dependency, not the class under test;
- stubs match the exact method arguments;
- `verify` checks behavior that the test requires;
- captors assert the captured object's values;
- no test passes only because a mock returned a default value.
