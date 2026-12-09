DigitalProductTest checks price validation and discount boundaries, ProductServiceTest checks reads, writes, search and summaries, and InMemoryProductRepositoryTest checks ID assignment, missing lookups and deletion.

ProductServiceTest mocks ProductRepository to isolate service behavior from storage, while verify and never check that writes occur only on the intended paths.

ProductService line coverage was 100%, and the discount tests exposed missing invalid-rate validation, while HTTP routing and exception-to-status conversion remain outside these unit tests.