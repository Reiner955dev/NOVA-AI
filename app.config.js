export default ({config})=>({
 ...config,
 expo:{
  ...config.expo,
  extra:{...(config.expo?.extra||{}),eas:{...(config.expo?.extra?.eas||{}),projectId:process.env.EAS_PROJECT_ID||config.expo?.extra?.eas?.projectId}}
 }
});
