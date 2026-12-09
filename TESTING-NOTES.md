DigitalProductTest checks price validation and discount boundaries, ProductServiceTest checks reads, writes, search and summaries, and InMemoryProductRepositoryTest checks ID assignment, missing lookups and deletion.

ProductServiceTest mocks ProductRepository to isolate service behaviour from storage, while verify and never check that writes occur only on the intended paths.

ProductService line coverage was 100%, and the discount tests exposed missing invalid-rate validation. Added HTTP tests cover controller responses and exception-to-status conversion; ProductController line coverage is 37%, GlobalExceptionHandler is 100%, and overall project line coverage is 51%.