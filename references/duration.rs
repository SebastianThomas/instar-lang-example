pub fn duration(
    repeat_chorus: bool,
    applause: i32,
    encore: bool,
) -> i32 {
    let prologue = (10 + 20) + applause;
    let chorus = 60 + applause;
    let choruses = if repeat_chorus {
        chorus + chorus
    } else {
        chorus
    };
    let extra = if encore { 20 + applause } else { 0 };
    prologue + choruses + extra
}
