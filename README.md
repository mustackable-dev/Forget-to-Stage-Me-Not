# Forget-to-Stage-Me-Not

This is a simple plugin for JetBrains IDEs to show a warning when you run into the following scenario during Git commit via the UI:

1. You have Staged some changes to your repository
2. In the meantime you made some more changes, which you did not explicitly Stage
3. You press `Commit and Push`, hoping that all your changes, staged and unstaged, will be committed and pushed

Unfortunately, by doing this, you just made and pushed a half-finished commit, and you need to do a second, walk-of-shame commit to acknowledge that you forgot to stage everything in the previous one.

`Forget-to-Stage-Me-Not` will display a warning when you are about to make this mistake.

It is like a digital [Great Mullein](https://en.wikipedia.org/wiki/Verbascum_thapsus) showing up at the last possible second to stop it from hitting the fan :)

![Forget-to-Stage-Me-Not](assets/OfficialPlantMascot.png)