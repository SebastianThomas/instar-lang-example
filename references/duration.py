def duration(
    repeat_chorus: bool,
    applause: int,
    encore: bool,
) -> int:
    prologue = (10 + 20) + applause
    chorus = 60 + applause
    if repeat_chorus:
        choruses = chorus + chorus
    else:
        choruses = chorus
    extra = 20 + applause if encore else 0
    return prologue + choruses + extra
