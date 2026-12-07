import getPayloadFromJWT from "./getPayloadFromJWT.ts";
export default function extractUsernameFromJWT(jwt: string){
    return getPayloadFromJWT(jwt).sub;
}