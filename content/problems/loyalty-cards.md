---
id: loyalty-cards
title: One customer, many cards
level: 4
concepts: [union-find, components]
lookalikes: [frequency, sort-patterns, intervals]
tier: interview
minutes: 35
signature: def merge_cards(cards: list[list[str]]) -> list[list[str]]:
tell: Records belong together if they share something, and that carries over from one record to the next.
transfer: true
related: [spare-cable]
---
# Statement
A shop has issued loyalty cards for years. On each card, the customer has left one or more contacts, for example a phone number or an e-mail address. Many customers have several cards, sometimes with different contacts.

Two cards belong to the same customer if they have at least one contact in common. This carries over: if card A shares a contact with B, and B shares one with C, all three belong to one customer.

Return one list per customer with all of that customer's contacts, without repetition and in alphabetical order. The order of the customers does not matter.

# Constraints
- 1 ≤ number of cards ≤ 10,000
- 1 ≤ contacts per card ≤ 10
- Each contact is a non-empty string of at most 30 characters
- A contact may appear twice on the same card

# Hints
1. Cards A and C have nothing in common. How can they still belong to the same person?
2. Comparing each card with each other card is too slow. Which question about a *contact* leads to the matching cards directly?
3. If a contact shows up that you have seen before, which two cards have to be joined?
4. Remember for each contact the first card on which it appeared. When it appears again, merge the two cards in a union find structure. At the end, collect the contacts by representative.

# Coach
## Card 1 has [x], card 2 has [y], card 3 has [x, y]. You process them in this order. What does that show?
- ( ) Cards 1 and 2 belong to different customers :: Card 3 shares x with card 1 and y with card 2, so all three belong together.
- (x) A later card can join groups that already exist :: Putting each card into the first matching group is not enough. Groups must be able to merge.
- ( ) The cards must be sorted by length first :: The same thing can happen with cards of equal length: [x, a], [y, b], [x, y].

## How do you find the cards that share a contact with the current one?
- ( ) Compare it with all earlier cards :: With 10,000 cards that is 50,000,000 pairs, each with up to 10 contacts per side.
- ( ) Sort all cards and compare neighbours :: Two cards can share their last contact and be far apart in the sorted order.
- (x) Look up each contact in a dictionary :: It stores the card where the contact appeared first. One card per contact is enough, since all others were joined with it.

## What does each group need at the end?
- (x) All contacts whose cards lead to the same root :: Go through the dictionary once and collect. Every contact appears there exactly once, so repetitions vanish by themselves.
- ( ) The contacts of the representative's own card :: The other cards of the group may contain contacts that this one lacks.
- ( ) The contacts that all cards of the group have in common :: Cards A and C need not share anything.

# Brute
time: O(n² · c)
space: O(n · c)
Keep a list of groups, each a set of contacts. For every new card, look through all groups, take out those that share a contact with it, and put the union back. With 10,000 customers, each card is compared with thousands of sets.

```python
def merge_cards(cards):
    groups = []
    for card in cards:
        merged, apart = set(card), []
        for group in groups:
            shared = False
            for contact in card:
                if contact in group:
                    shared = True
            if shared:
                merged |= group
            else:
                apart.append(group)
        groups = apart + [merged]
    return [sorted(g) for g in groups]
```

# Optimal
time: O(N log N) for N contacts in total
space: O(N)
Treat the cards as items of a union find structure. A dictionary leads from each contact to the first card that showed it. If the contact appears again, merge the two cards. Afterwards every contact goes into the list of its card's representative. The logarithm comes only from sorting the output.

```python
from collections import defaultdict

def merge_cards(cards):
    parent = list(range(len(cards)))

    def find(x):
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x

    first = {}                        # contact -> first card
    for i, card in enumerate(cards):
        for contact in card:
            j = first.setdefault(contact, i)
            parent[find(i)] = find(j)

    people = defaultdict(list)
    for contact, i in first.items():
        people[find(i)].append(contact)
    return [sorted(p) for p in people.values()]
```

# Idiomatic
time: O(N log N) for N contacts in total
space: O(N)
All cards are known from the start, so an ordinary graph walk works too. The contacts are the nodes. Every contact on a card is linked with the card's first contact, which is enough to hold the card together. Then collect everything that can be reached.

```python
from collections import defaultdict

def merge_cards(cards):
    near = defaultdict(set)
    for card in cards:
        for contact in card:
            near[card[0]].add(contact)
            near[contact].add(card[0])
    seen, out = set(), []
    for start in list(near):
        if start in seen:
            continue
        seen.add(start)
        person, stack = [], [start]
        while stack:
            contact = stack.pop()
            person.append(contact)
            fresh = near[contact] - seen
            seen |= fresh
            stack.extend(fresh)
        out.append(sorted(person))
    return out
```

# Correctness
Two cards end up in one group exactly when a chain of cards connects them in which neighbours share a contact.

If two cards share a contact, both are merged with the first card that showed it, and so with each other. Along a chain, all cards therefore end up in the same group. In the other direction, a merge happens only between two cards that share a contact, so no cards are joined without such a chain.

Every contact is stored once, under its first card. All other cards with this contact are in the same group, so it appears in exactly one list, and that is the right one.

# Wrong turns
- Adding a card to the first matching group and stopping there. With [x], [y], [x, y] two customers remain instead of one.
- Merging a card with a contact's first card, but collecting the results before all cards are processed. Representatives still change.
- Sorting the cards or groups first. Common contacts do not have to be neighbours in any order.

# Interview
- New cards arrive every day. Which version do you keep? => Union find with the dictionary. Each new card costs almost constant time per contact, whereas the graph walk starts from the beginning.
- What if a shared phone number of a company joins many strangers? => Then the rule is wrong, not the algorithm. Ignore contacts that appear on suspiciously many cards, or demand two in common.
- Why link each contact only with the first one of the card and not with all others? => The group is connected either way. A card with 10 contacts then needs 9 links instead of 45.

# Edge cases
- A single card.
- A contact twice on the same card.
- Two identical cards.
- A late card that joins two groups.

# Bug
tag: stale-state
The dictionary remembers the *representative* at the time the contact was first seen. That representative may later be merged into another group. When the results are collected, the outdated value is used without a new `find`, and one customer falls apart into two.

```python
from collections import defaultdict

def merge_cards(cards):
    parent = list(range(len(cards)))

    def find(x):
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x

    first = {}
    for i, card in enumerate(cards):
        for contact in card:
            j = first.setdefault(contact, find(i))
            parent[find(i)] = find(j)

    people = defaultdict(list)
    for contact, i in first.items():
        people[i].append(contact)
    return [sorted(p) for p in people.values()]
```

# Tests
```tests
entry = "merge_cards"
compare = "unordered"
examples = [
    (([["ann@x", "555"], ["bob@y"], ["555", "ann@z"]],), [["555", "ann@x", "ann@z"], ["bob@y"]], "cards 1 and 3 share 555"),
    (([["x"], ["y"], ["x", "y"]],), [["x", "y"]], "the third card joins the first two"),
]
edges = [(([["a"]],), "single"), (([["b", "b", "a"]],), "duplicates"), (([["a"], ["b"], ["c"]],), "nothing-shared"), (([["a", "b"], ["a", "b"]],), "identical"), (([["a", "b"], ["c", "d"], ["e", "f"], ["d", "e"], ["f", "a"]],), "late-merge")]
def gen(rng):
    return ([[rng.choice("abcdefgh") for _ in range(rng.randint(1, 3))] for _ in range(rng.randint(1, 6))],)
def big(rng, n):
    cards = [["p%d" % rng.randrange(4 * n), "m%d" % i] for i in range(n)]
    return (cards,)
sizes = [600, 2400, 9600]
```
