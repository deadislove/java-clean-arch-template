# Reference Domain

This template ships with two working bounded contexts, **User** and **Product**, so that cloning the repo gives you something that runs, not just folders. They are not a real product's domain model. Treat them as worked examples: read how they're built, then replace them with whatever your actual business tracks.

This document explains what each one models, where its boundaries are, and what was left out on purpose.

## Why two contexts, not one

A single example risks teaching the wrong lesson: that the package layout was designed around one entity's shape. Two contexts that don't reference each other at all prove the opposite: the four-layer split (`domain` → `application` → `infrastructure` → `interfaces`) is a repeatable shape, not a one-off. If you can add a third context by copying the `user` packages, renaming, and adjusting fields, the architecture is doing its job.

## User

A `User` is an account identifier: a username and an email address, nothing else.

Invariants enforced at the persistence layer (`UserJpaEntity`, see `infrastructure/persistence/entity`):

- `username` is unique.
- `email` is unique.
- Both are required; there's no concept of a partially-registered user in this template.

What's deliberately absent:

- **No password or credential handling.** Authentication is its own concern with its own security review surface (hashing, token issuance, session management). Bolting a half-implemented version onto a template would be worse than leaving it out. Anyone adopting this repo should wire in whatever auth system their organization already trusts (OAuth provider, internal SSO, etc.) instead of inheriting ours.
- **No roles or permissions.** Authorization schemes vary too much by organization to model generically.
- **No soft delete, audit trail, or versioning.** `DeleteUserUseCase` does a hard delete. If your domain needs to retain history, that's a real design decision. Make it on purpose, don't assume the template's choice is yours.

## Product

A `Product` is a catalog entry: a name, an optional description, and a price.

Invariants:

- `name` is required.
- `price` is required and non-negative (`@DecimalMin(0.0)` on the inbound DTO, see `interfaces/http/dto/product/CreateProductRequestDto`). There is no currency field; the template assumes a single-currency catalog, which is almost certainly wrong for a real multi-market product and is the kind of thing you'd revisit first.

What's deliberately absent:

- **No inventory or stock tracking.** That's a different bounded context with its own consistency requirements (concurrent decrement, reservation, backorder) and doesn't belong fused into "what is a product."
- **No categories, variants, or pricing tiers.** Those are real product-catalog concerns; they were left out so the example stays small enough to read in one sitting.

## What to do with this

If you're adopting the template for an actual system, don't extend `User` or `Product` to fit your domain. Delete them once you understand the pattern, and build your own bounded contexts from scratch following the same four-layer shape. The mechanical steps are in [`architecture.md`](./architecture.md#adding-a-new-bounded-context). Keeping an unrelated `Product` entity around "because it was already there" is how templates rot into dead code.

The one idea worth keeping regardless of domain: a bounded context's business rules live in `domain` and `application`, expressed as plain Java with no framework imports. Everything under `infrastructure` and `interfaces` is replaceable plumbing. If a change to your actual business rule requires editing a JPA entity or a `@RestController`, something has leaked across the boundary.
