package com.example.data.model

enum class PassingThreshold(val title: String, val requiredVotes: Int, val description: String) {
    SIMPLE_MAJORITY("Simple Majority (3 of 5)", 3, "Requires at least 3 'Yes' votes to approve."),
    SUPERMAJORITY("Supermajority (4 of 5)", 4, "Requires at least 4 'Yes' votes for strong consensus."),
    UNANIMOUS("Unanimous (5 of 5)", 5, "Requires all 5 residents to vote 'Yes' before adoption.")
}

data class HouseProposal(
    val title: String = "Proposal: Adopt a Cat for Our 5-Resident Household",
    val description: String = "An official household vote on whether to bring a feline companion into our shared home. All votes are 100% anonymous to prevent social pressure.",
    val totalResidents: Int = 5,
    val passingThreshold: PassingThreshold = PassingThreshold.SUPERMAJORITY,
    val rulesSummary: List<String> = listOf(
        "Litter Box: Cleaned daily on a weekly rotating schedule among cat adopters.",
        "Vet & Food Fund: Dedicated shared monthly budget so non-owners aren't burdened.",
        "Allergy Safety: Regular grooming, HEPA air purifier in living room, bedroom door boundaries respected.",
        "Scratching & Furniture: Cat scratching posts & tree provided in common areas.",
        "Vacation Care: Pre-agreed caregiving plan when residents travel."
    )
)
