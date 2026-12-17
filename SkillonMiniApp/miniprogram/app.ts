// app.ts
App<IAppOption>({
  globalData: {
    launchReady: false
  },
  onLaunch() {
    this.globalData.launchReady = true;
  },
});
